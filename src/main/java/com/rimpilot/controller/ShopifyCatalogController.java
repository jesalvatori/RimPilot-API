package com.rimpilot.controller;

import com.rimpilot.model.ShopifyCatalogProduct;
import com.rimpilot.repository.ShopifyCatalogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Imports publicly listed wheel products from a locally uploaded Shopify Products CSV.
 * Never imports supplier costs, margins, or private supplier prices.
 */
@RestController
@RequestMapping("/api/catalog/shopify")
public class ShopifyCatalogController {
    private final ShopifyCatalogRepository repository;
    private final JsonMapper mapper;

    public ShopifyCatalogController(ShopifyCatalogRepository repository, JsonMapper mapper) {
        this.repository=repository;
        this.mapper=mapper;
    }

    @GetMapping
    public List<ShopifyCatalogProduct> list() {
        return repository.findAll().stream()
            .sorted(Comparator.comparing(ShopifyCatalogProduct::getTitle,String.CASE_INSENSITIVE_ORDER))
            .toList();
    }

    public record ImportSummary(int imported, int updated, int skipped, int totalProducts,
                                List<String> warnings) {}

    private record ShopifyRow(String handle,String title,String html,String type,String status,
                              String image,String variantImage,String price,String option1,String option2,String option3) {}
    private static final String[] NECESSARY={"Handle","Title","Variant Price","Image Src","Status"};

    @PostMapping(value="/import",consumes="multipart/form-data")
    @Transactional
    public ImportSummary upload(@RequestParam("file") MultipartFile file,
                                @RequestParam("storeUrl") String storeUrl,
                                @RequestParam(value="currency",defaultValue="") String currency,
                                HttpServletRequest request) {
        // Local workspace only; never expose a remote unauthenticated bulk write endpoint.
        String remote=request.getRemoteAddr();
        if(!Set.of("127.0.0.1","0:0:0:0:0:0:0:1","::1").contains(remote))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Catalog import is restricted to localhost");
        if(file.isEmpty()||file.getSize()>5_000_000)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Provide a CSV under 5 MB");
        String origin=validatedStoreUrl(storeUrl);
        String ccy=currency.trim().toUpperCase(Locale.ROOT);
        if(!ccy.isEmpty()&&!Set.of("USD","EUR","GBP","BRL","CAD","AUD").contains(ccy))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Unsupported currency");

        Map<String,List<ShopifyRow>> grouped=new LinkedHashMap<>();
        try(InputStreamReader reader=new InputStreamReader(file.getInputStream(),StandardCharsets.UTF_8);
            CSVParser parser=CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true).get().parse(reader)) {
            Map<String,Integer> header=parser.getHeaderMap();
            for(String required:NECESSARY)if(!header.containsKey(required))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Missing CSV column: "+required);
            for(CSVRecord row:parser) {
                String handle=field(row,"Handle").trim();
                if(handle.isEmpty())continue;
                if(!handle.matches("[a-zA-Z0-9][a-zA-Z0-9_-]{0,254}"))continue;
                grouped.computeIfAbsent(handle,k->new ArrayList<>()).add(new ShopifyRow(
                    handle,field(row,"Title"),field(row,"Body (HTML)"),
                    field(row,"Type"),field(row,"Status"),
                    field(row,"Image Src"),field(row,"Variant Image"),field(row,"Variant Price"),
                    field(row,"Option1 Value"),field(row,"Option2 Value"),field(row,"Option3 Value")));
            }
        } catch(ResponseStatusException ex){throw ex;}
          catch(Exception ex){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Could not read Shopify CSV. Confirm CSV encoding and formatting.");
        }

        int imported=0,updated=0,skipped=0;
        List<String> warnings=new ArrayList<>();
        for(Map.Entry<String,List<ShopifyRow>> entry:grouped.entrySet()) {
            List<ShopifyRow> rows=entry.getValue();
            ShopifyRow main=rows.stream().filter(r->!r.title().isBlank()).findFirst().orElse(null);
            if(main==null){skipped++;continue;}
            String type=main.type().trim();
            // Exclude non-wheel accessories/services.
            if(type.toLowerCase(Locale.ROOT).contains("tool")||
               main.title().toLowerCase(Locale.ROOT).contains("fitment tool")){skipped++;continue;}
            ShopifyCatalogProduct product=repository.findByHandle(entry.getKey()).orElse(null);
            boolean newProduct=product==null;
            if(newProduct)product=new ShopifyCatalogProduct();
            product.setHandle(entry.getKey());
            product.setTitle(limit(main.title().trim(),300));
            product.setDescription(limit(stripHtml(main.html()),6000));
            product.setProductType(limit(type,200));
            String status=main.status().isBlank()?"draft":main.status().toLowerCase(Locale.ROOT);
            product.setStatus(status.equals("active")?"active":"draft");
            product.setProductUrl(origin+"/products/"+entry.getKey());

            LinkedHashSet<String> images=new LinkedHashSet<>();
            List<Map<String,Object>> variants=new ArrayList<>();
            LinkedHashSet<BigDecimal> prices=new LinkedHashSet<>();
            for(ShopifyRow row:rows){
                safeImage(row.image()).ifPresent(images::add);
                safeImage(row.variantImage()).ifPresent(images::add);
                if(!row.price().isBlank()){
                    BigDecimal value=null;
                    try {
                        value=new BigDecimal(row.price().trim());
                        if(value.signum()<0||value.compareTo(new BigDecimal("99999999"))>0)value=null;
                    }catch(NumberFormatException ignored){}
                    if(value!=null)prices.add(value);
                    Map<String,Object> v=new LinkedHashMap<>();
                    v.put("option1",limit(row.option1(),150));
                    v.put("option2",limit(row.option2(),150));
                    v.put("option3",limit(row.option3(),150));
                    v.put("listedPrice",value);
                    variants.add(v);
                }
            }
            product.setImageUrl(images.stream().findFirst().orElse(null));
            BigDecimal first=prices.stream().findFirst().orElse(null);
            product.setListedPrice(first);
            product.setPriceCurrency(ccy.isEmpty()?null:ccy);
            product.setPriceNote(prices.size()>1?"Multiple variant prices":first==null?"No valid listed price":
                first.signum()==0?"Zero price — review required":"Storefront listing — unit/set unverified");
            try {
                product.setVariantsJson(mapper.writeValueAsString(variants));
                product.setImageUrlsJson(mapper.writeValueAsString(images));
            }catch(Exception ex){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Could not encode catalog metadata");}
            product.setImportedAt(LocalDateTime.now());
            repository.save(product);
            if(newProduct)imported++;else updated++;
            if(first==null||first.signum()==0||first.compareTo(new BigDecimal("8000"))>0||prices.size()>1)
                if(warnings.size()<25)warnings.add(entry.getKey()+": check published prices");
        }
        return new ImportSummary(imported,updated,skipped,grouped.size(),warnings);
    }

    private static String field(CSVRecord row,String key) {
        try{return row.isMapped(key)&&row.isSet(key)?row.get(key):"";}catch(Exception ex){return "";}
    }
    private static String limit(String text,int max){return text==null?"":text.substring(0,Math.min(max,text.length()));}
    private static String stripHtml(String html){
        return html.replaceAll("(?is)<script\\b[^>]*>.*?</script>"," ")
            .replaceAll("(?is)<style\\b[^>]*>.*?</style>"," ")
            .replaceAll("<[^>]*>"," ").replace("&nbsp;"," ").replace("&amp;","&")
            .replace("&quot;","\\\"").replaceAll("\\s+"," ").trim();
    }
    private static Optional<String> safeImage(String image){
        try{
            URI uri=URI.create(image.trim());
            if("https".equalsIgnoreCase(uri.getScheme())&&uri.getHost()!=null&&
                (uri.getHost().equals("cdn.shopify.com")||uri.getHost().endsWith(".shopify.com")))
                return Optional.of(image.trim());
        }catch(Exception ignored){}
        return Optional.empty();
    }
    private static String validatedStoreUrl(String url){
        try{
            URI uri=URI.create(url.trim());
            if(!"https".equalsIgnoreCase(uri.getScheme())||uri.getHost()==null||
                uri.getUserInfo()!=null||uri.getQuery()!=null||uri.getFragment()!=null)
                throw new IllegalArgumentException();
            if(!uri.getPath().isBlank()&&!uri.getPath().equals("/"))
                throw new IllegalArgumentException();
            return "https://"+uri.getAuthority().toLowerCase(Locale.ROOT);
        }catch(Exception ex){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter the public store homepage URL, for example https://shop.example");
        }
    }
}
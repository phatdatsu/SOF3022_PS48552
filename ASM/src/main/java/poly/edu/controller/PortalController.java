package poly.edu.controller;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import poly.edu.entity.*;
import poly.edu.repository.*;

@Controller
public class PortalController {
    private final ConsultationPackageRepository packages;private final ConsultationCategoryRepository categories;private final ConsultantRepository consultants;private final BookingRepository bookings;
    public PortalController(ConsultationPackageRepository p,ConsultationCategoryRepository c,ConsultantRepository s,BookingRepository b){packages=p;categories=c;consultants=s;bookings=b;}
    @GetMapping({"/","/home/index"}) public String home(Model m){
        m.addAttribute("featuredPackages",packages.findByActiveTrue().stream().limit(3).toList());
        m.addAttribute("newPackages",packages.findAll(Sort.by("id").descending()).stream().filter(p->Boolean.TRUE.equals(p.getActive())).limit(6).toList());
        m.addAttribute("popular",packages.popular());m.addAttribute("featuredConsultants",consultants.findByActiveTrue());m.addAttribute("totalPackages",packages.count());m.addAttribute("totalBookings",bookings.count());
        return "home/index";
    }
    @GetMapping("/home/about") public String about(Model m){m.addAttribute("totalPackages",packages.count());m.addAttribute("totalConsultants",consultants.count());return "home/about";}
    @GetMapping("/home/help") public String help(){return "home/help";}
    @ResponseBody @GetMapping("/system/status") public Map<String,String> status(){return Map.of("application","CareerPath Booking","phase","ASM2","status","UP");}
    @GetMapping({"/consultation/list","/consultation/search","/consultation/search-price"})
    public String list(@RequestParam(defaultValue="") String keyword,@RequestParam(defaultValue="") String category,@RequestParam(required=false) BigDecimal min,@RequestParam(required=false) BigDecimal max,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="name") String sort,@RequestParam(defaultValue="asc") String dir,Model m){
        return catalog(keyword,category,min,max,page,sort,dir,m);
    }
    @GetMapping("/consultation/category/{id}") public String category(@PathVariable String id,Model m){return catalog("",id,null,null,0,"name","asc",m);}
    private String catalog(String keyword,String category,BigDecimal min,BigDecimal max,int page,String sort,String dir,Model m){
        if(!Set.of("name","price","id").contains(sort))sort="name";
        Page<ConsultationPackage> result=packages.search(keyword.trim(),category,min,max,true,PageRequest.of(Math.max(0,page),6,Sort.by("desc".equals(dir)?Sort.Direction.DESC:Sort.Direction.ASC,sort).and(Sort.by("id"))));
        m.addAttribute("page",result);m.addAttribute("packages",result.getContent());m.addAttribute("categories",categories.findAll());m.addAttribute("keyword",keyword);m.addAttribute("selectedCategory",category);m.addAttribute("minPrice",min);m.addAttribute("maxPrice",max);m.addAttribute("sort",sort);m.addAttribute("dir",dir);return "consultation/list";
    }
    @GetMapping("/consultation/detail/{id}") public String detail(@PathVariable Integer id,Model m){
        ConsultationPackage p=packages.findById(id).filter(x->Boolean.TRUE.equals(x.getActive())).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        m.addAttribute("pkg",p);m.addAttribute("relatedPackages",packages.findByCategory_Id(p.getCategoryId()).stream().filter(x->!x.getId().equals(id)&&Boolean.TRUE.equals(x.getActive())).toList());return "consultation/detail";
    }
}

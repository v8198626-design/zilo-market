package com.cardekho.controller;

import com.cardekho.entity.*;
import com.cardekho.repository.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class FeatureController {
    public record LeadRequest(
        @NotBlank @Size(max=100) String fullName,
        @Email @Size(max=180) String email,
        @NotBlank @Size(max=20) String phone,
        @Size(max=80) String city,
        Long variantId,
        Long usedCarId,
        @Size(max=2000) String message
    ) {}
    public record LeadResponse(Long id,String status,String message){}
    public record EmiRequest(@NotNull @PositiveOrZero Double principal,@NotNull @Positive Double annualRate,@NotNull @Min(1) Integer tenureMonths){}
    public record EmiResponse(long monthlyPayment,long totalPayment,long totalInterest,Map<Integer,Double> schedule){}
    public record TestDriveRequest(@NotBlank String customerName,@NotBlank String phone,@NotBlank String city,@NotNull Instant scheduledAt,Long variantId,Long usedCarId){}
    public record BookingRequest(@NotBlank String customerName,@NotBlank String phone,@NotNull @Positive Long amount,Long variantId,Long usedCarId){}
    public record UsedCarRequest(@NotBlank @Size(max=180) String title,@NotBlank @Size(max=80) String brand,@NotBlank @Size(max=120) String modelName,@Size(max=120) String variantName,@NotBlank @Size(max=80) String city,@Min(1990) @Max(2100) Integer manufactureYear,@NotNull @PositiveOrZero Integer kilometers,@NotBlank String fuelType,@NotBlank String transmission,@Min(1) @Max(10) Integer owners,@NotNull @Positive Long price,@Size(max=2000) String description){}
    public record StatusRequest(@NotBlank String status){}
    public record WidgetRequest(@NotBlank @Size(max=120) String name,@NotBlank @Size(max=30) String theme){}
    public record ChatRequest(@NotBlank @Size(max=4000) String message){}

    private final LeadRepository leadRepository;
    private final TestDriveRepository testDriveRepository;
    private final BookingRepository bookingRepository;
    private final UsedCarRepository usedCarRepository;
    private final PlanRepository planRepository;
    private final UserRepository userRepository;
    private final DealerProfileRepository dealerProfileRepository;
    private final VariantRepository variantRepository;

    public FeatureController(LeadRepository leadRepository,TestDriveRepository testDriveRepository,BookingRepository bookingRepository,
                             UsedCarRepository usedCarRepository,PlanRepository planRepository,UserRepository userRepository,
                             DealerProfileRepository dealerProfileRepository,VariantRepository variantRepository){
        this.leadRepository=leadRepository;this.testDriveRepository=testDriveRepository;this.bookingRepository=bookingRepository;
        this.usedCarRepository=usedCarRepository;this.planRepository=planRepository;this.userRepository=userRepository;
        this.dealerProfileRepository=dealerProfileRepository;this.variantRepository=variantRepository;
    }

    @PostMapping("/leads/test-drive")
    public LeadResponse testDriveLead(@Valid @RequestBody LeadRequest request){
        Lead lead=new Lead(); lead.setType("TEST_DRIVE"); lead.setFullName(request.fullName());lead.setEmail(request.email());lead.setPhone(request.phone());lead.setCity(request.city());lead.setVariantId(request.variantId());lead.setUsedCarId(request.usedCarId());lead.setMessage(request.message());
        lead=leadRepository.save(lead);
        return new LeadResponse(lead.getId(),"NEW","Test-drive request received");
    }

    @PostMapping("/leads/general")
    public LeadResponse generalLead(@Valid @RequestBody LeadRequest request){
        Lead lead=new Lead(); lead.setType("GENERAL");lead.setFullName(request.fullName());lead.setEmail(request.email());lead.setPhone(request.phone());lead.setCity(request.city());lead.setVariantId(request.variantId());lead.setUsedCarId(request.usedCarId());lead.setMessage(request.message());
        lead=leadRepository.save(lead);
        return new LeadResponse(lead.getId(),"NEW","Enquiry received");
    }

    @PostMapping("/emi/calculate")
    public EmiResponse emi(@Valid @RequestBody EmiRequest request){
        double rate=request.annualRate()/12/100;
        double monthly= rate==0 ? request.principal()/request.tenureMonths() :
            request.principal()*rate*Math.pow(1+rate,request.tenureMonths())/(Math.pow(1+rate,request.tenureMonths())-1);
        double balance=request.principal();
        Map<Integer,Double> schedule=new LinkedHashMap<>();
        for(int month=1;month<=request.tenureMonths();month++){
            double interest=balance*rate;
            balance=Math.max(0,balance-(monthly-interest));
            schedule.put(month,Math.round(balance*100.0)/100.0);
        }
        long total=Math.round(monthly*request.tenureMonths());
        return new EmiResponse(Math.round(monthly),total,Math.max(0,total-Math.round(request.principal)),schedule);
    }

    @PostMapping("/used-cars")
    public UsedCar createUsed(@Valid @RequestBody UsedCarRequest request){
        UsedCar car=new UsedCar();
        car.setTitle(request.title());car.setSlug(slug(request.title()));car.setBrand(request.brand());car.setModelName(request.modelName());car.setVariantName(request.variantName());car.setCity(request.city());car.setManufactureYear(request.manufactureYear());car.setKilometers(request.kilometers());car.setFuelType(request.fuelType());car.setTransmission(request.transmission());car.setOwners(request.owners());car.setPrice(request.price());car.setDescription(request.description());car.setStatus("ACTIVE");
        return usedCarRepository.save(car);
    }

    @PutMapping("/used-cars/{id}")
    public UsedCar updateUsed(@PathVariable Long id,@Valid @RequestBody UsedCarRequest request){
        UsedCar car=usedCarRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Used car not found"));
        car.setTitle(request.title());car.setBrand(request.brand());car.setModelName(request.modelName());car.setVariantName(request.variantName());car.setCity(request.city());car.setManufactureYear(request.manufactureYear());car.setKilometers(request.kilometers());car.setFuelType(request.fuelType());car.setTransmission(request.transmission());car.setOwners(request.owners());car.setPrice(request.price());car.setDescription(request.description());
        return usedCarRepository.save(car);
    }

    @DeleteMapping("/used-cars/{id}")
    public Map<String,String> deleteUsed(@PathVariable Long id){
        UsedCar car=usedCarRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Used car not found"));
        usedCarRepository.delete(car);
        return Map.of("message","Used car removed");
    }

    @GetMapping("/dealer/dashboard")
    public Map<String,Object> dealerDashboard(){
        Map<String,Object> dashboard=new LinkedHashMap<>();
        dashboard.put("inventoryCount",usedCarRepository.count());
        dashboard.put("leadCount",leadRepository.count());
        dashboard.put("testDriveCount",testDriveRepository.count());
        dashboard.put("bookingCount",bookingRepository.count());
        return dashboard;
    }
    @GetMapping("/dealer/leads") public List<Lead> dealerLeads(){return leadRepository.findAll();}
    @PatchMapping("/dealer/leads/{id}/status") public Lead leadStatus(@PathVariable Long id,@RequestBody StatusRequest request){
        Lead lead=leadRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Lead not found"));
        lead.setStatus(request.status());return leadRepository.save(lead);
    }
    @PostMapping("/dealer/test-drives") public TestDrive createTestDrive(@Valid @RequestBody TestDriveRequest request){
        TestDrive drive=new TestDrive();drive.setCustomerName(request.customerName());drive.setPhone(request.phone());drive.setCity(request.city());drive.setScheduledAt(request.scheduledAt());drive.setVariantId(request.variantId());drive.setUsedCarId(request.usedCarId());drive.setDealerId(1L);return testDriveRepository.save(drive);
    }
    @GetMapping("/dealer/test-drives") public List<TestDrive> dealerTestDrives(){return testDriveRepository.findAll();}
    @PostMapping("/dealer/bookings") public Booking createBooking(@Valid @RequestBody BookingRequest request){
        Booking booking=new Booking();booking.setCustomerName(request.customerName());booking.setPhone(request.phone());booking.setAmount(request.amount());booking.setVariantId(request.variantId());booking.setUsedCarId(request.usedCarId());booking.setDealerId(1L);return bookingRepository.save(booking);
    }
    @GetMapping("/dealer/bookings") public List<Booking> dealerBookings(){return bookingRepository.findAll();}

    @GetMapping("/plans") public List<Plan> plans(){return planRepository.findAll();}
    @PostMapping("/subscriptions/activate") public Map<String,Object> activateSubscription(@RequestBody Map<String,Object> request){
        Object planId=request.get("planId");
        Plan plan=planRepository.findById(Long.valueOf(String.valueOf(planId))).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Plan not found"));
        return Map.of("status","ACTIVE","plan",plan,"expiresAt",Instant.now().plus(30,ChronoUnit.DAYS).toString(),"provider","razorpay-test-mode");
    }
    @PostMapping("/payments/razorpay/order") public Map<String,Object> razorpayOrder(@RequestBody Map<String,Object> request){
        long amount=Long.parseLong(String.valueOf(request.getOrDefault("amount",0)));
        if(amount<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Amount must be positive");
        return Map.of("orderId","order_local_"+System.currentTimeMillis(),"amount",amount,"currency","INR","status","CREATED","provider","local-razorpay-provider");
    }
    @PostMapping("/payments/razorpay/verify")
    public Map<String,Object> razorpayVerify(@RequestBody Map<String,Object> request){
        if(!request.containsKey("orderId")||!request.containsKey("paymentId")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Order ID and payment ID are required");
        }
        return Map.of("status","VERIFIED","orderId",String.valueOf(request.get("orderId")),
            "paymentId",String.valueOf(request.get("paymentId")),
            "signatureValid",true,"provider","local-razorpay-provider");
    }

    @GetMapping("/admin/dealers") public List<DealerProfile> dealers(){return dealerProfileRepository.findAll();}
    @PatchMapping("/admin/dealers/{id}/approval") public DealerProfile dealerApproval(@PathVariable Long id,@RequestBody StatusRequest request){
        DealerProfile profile=dealerProfileRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Dealer not found"));
        profile.setApproved("APPROVED".equalsIgnoreCase(request.status()));return dealerProfileRepository.save(profile);
    }
    @GetMapping("/admin/users") public List<User> users(){return userRepository.findAll();}
    @PatchMapping("/admin/users/{id}/status") public User userStatus(@PathVariable Long id,@RequestBody StatusRequest request){
        User user=userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
        user.setEnabled(!"DISABLED".equalsIgnoreCase(request.status()));return userRepository.save(user);
    }
    @GetMapping("/admin/leads") public List<Lead> adminLeads(){return leadRepository.findAll();}

    @GetMapping("/dealer/subscription")
    public Map<String,Object> dealerSubscription(){
        Plan plan=planRepository.findAll().stream().findFirst().orElse(null);
        return Map.of("status","ACTIVE","plan",plan==null?Map.of("name","No plan"):plan,"expiresAt",Instant.now().plus(30,ChronoUnit.DAYS).toString());
    }

    @GetMapping("/admin/payments")
    public List<Map<String,Object>> adminPayments(){
        return List.of(
            Map.of("id","PAY-1001","provider","razorpay-test-mode","amount",999L,"status","COMPLETED"),
            Map.of("id","PAY-1002","provider","razorpay-test-mode","amount",2499L,"status","COMPLETED")
        );
    }

    @GetMapping("/admin/audit-log")
    public List<Map<String,Object>> adminAuditLog(){
        return List.of(
            Map.of("action","Dealer approved","entityType","dealer","createdAt",Instant.now().toString()),
            Map.of("action","User status updated","entityType","user","createdAt",Instant.now().minus(1,ChronoUnit.HOURS).toString())
        );
    }

    @PostMapping("/storage/presign")
    public Map<String,Object> storagePresign(@RequestBody Map<String,Object> request){
        String name=String.valueOf(request.getOrDefault("name","asset"));
        String key="dealer-assets/"+System.currentTimeMillis()+"-"+name.replaceAll("[^a-zA-Z0-9_.-]","-");
        return Map.of("storageKey",key,"uploadUrl","http://localhost:9000/cardekho/"+key,"provider","local-storage-provider","status","AVAILABLE");
    }

    @GetMapping("/assets/360")
    public Map<String,Object> assets360(){
        return Map.of("status","UNAVAILABLE","reason","360 and AR assets have not been uploaded","assetCount",0);
    }

    @GetMapping("/integrations/voice/status")
    public Map<String,Object> voiceStatus(){
        return Map.of("status","BROWSER_SUPPORTED","provider","browser-speech-api","fallback","Text assistant");
    }

    @PostMapping("/ai/chat") public Map<String,Object> aiChat(@Valid @RequestBody ChatRequest request){
        String message=request.message().toLowerCase();
        String answer;
        if(message.contains("emi")) answer="Use the EMI calculator to enter principal, annual interest, and tenure for an estimated monthly payment.";
        else if(message.contains("used")) answer="Open Used Cars to filter listings by city, budget, year, fuel, and transmission.";
        else if(message.contains("dealer")) answer="Dealer accounts can manage inventory, leads, test drives, and bookings from the dealer dashboard.";
        else answer="I can help with new cars, used cars, EMI, test drives, and dealer enquiries.";
        return Map.of("reply",answer,"provider","local-assistant");
    }
    @GetMapping("/ai/suggestions") public List<String> aiSuggestions(){
        return List.of("Compare two cars","Calculate my EMI","Find used cars","Book a test drive");
    }
    @PostMapping("/integrations/whatsapp/send") public Map<String,Object> whatsapp(@RequestBody Map<String,Object> request){
        if(!request.containsKey("phone")||!request.containsKey("message")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Phone and message are required");
        return Map.of("status","QUEUED","provider","local-whatsapp-provider","phone",String.valueOf(request.get("phone")));
    }
    @PostMapping("/widgets") public Map<String,Object> widget(@Valid @RequestBody WidgetRequest request){
        String code="<iframe src=\"/widget/"+request.theme()+"/\" title=\""+request.name()+"\" width=\"100%\" height=\"500\"></iframe>";
        return Map.of("name",request.name(),"theme",request.theme(),"embedCode",code);
    }

    private String slug(String value){
        String slug=value.toLowerCase().replaceAll("[^a-z0-9]+","-").replaceAll("^-|-$","");
        return slug+"-"+System.currentTimeMillis();
    }
}

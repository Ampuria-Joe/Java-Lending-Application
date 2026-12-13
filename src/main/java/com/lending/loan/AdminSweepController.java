package com.lending.loan;
import org.springframework.web.bind.annotation.*; import java.time.LocalDate; import java.util.Map;
@RestController @RequestMapping("/api/admin/sweeps") public class AdminSweepController {
 private final OverdueService service; public AdminSweepController(OverdueService s){service=s;}
 @PostMapping("/overdue") public Map<String,Object> sweep(@RequestParam(required=false) LocalDate asOf){LocalDate date=asOf==null?LocalDate.now():asOf;return Map.of("asOf",date,"loansMarkedOverdue",service.sweep(date));}
}

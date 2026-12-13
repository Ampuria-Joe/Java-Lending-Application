package com.lending.loan;
import org.springframework.scheduling.annotation.Scheduled; import org.springframework.stereotype.Component; import java.time.LocalDate;
@Component public class OverdueScheduler {
 private final OverdueService service; public OverdueScheduler(OverdueService s){service=s;}
 @Scheduled(cron="${app.sweep.cron:0 0 1 * * *}", zone="${app.sweep.zone:Africa/Nairobi}") public void runDaily(){service.sweep(LocalDate.now());}
}

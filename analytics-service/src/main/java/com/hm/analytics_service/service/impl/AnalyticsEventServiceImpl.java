package com.hm.analytics_service.service.impl;

import com.hm.analytics_service.entity.*;
import com.hm.analytics_service.event.*;
import com.hm.analytics_service.repository.*;
import com.hm.analytics_service.service.AnalyticsEventService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class AnalyticsEventServiceImpl implements AnalyticsEventService {
    private final ProcessedEventRepository processedEvents; private final BranchSummaryRepository branches;
    private final BranchDailyStatsRepository branchDaily; private final BillingDailyStatsRepository billingDaily;
    private final DoctorWorkloadRepository doctors; private final NurseWorkloadRepository nurses;
    private final PatientAdmissionRepository admissions; private final LengthOfStayRecordRepository stays;

    public AnalyticsEventServiceImpl(ProcessedEventRepository processedEvents,BranchSummaryRepository branches,BranchDailyStatsRepository branchDaily,BillingDailyStatsRepository billingDaily,DoctorWorkloadRepository doctors,NurseWorkloadRepository nurses,PatientAdmissionRepository admissions,LengthOfStayRecordRepository stays){this.processedEvents=processedEvents;this.branches=branches;this.branchDaily=branchDaily;this.billingDaily=billingDaily;this.doctors=doctors;this.nurses=nurses;this.admissions=admissions;this.stays=stays;}

    private boolean markProcessed(UUID eventId){
        if(processedEvents.existsById(eventId)) return false;
        try { processedEvents.saveAndFlush(new ProcessedEvent(eventId)); return true; }
        catch(DataIntegrityViolationException ex){return false;}
    }
    private BranchSummary branch(UUID id,String name){BranchSummary b=branches.findById(id).orElseGet(BranchSummary::new);b.setBranchId(id);if(name!=null)b.setBranchName(name);return b;}
    private BranchDailyStats branchDay(UUID id,LocalDate date){return branchDaily.findById(new BranchDailyStatsId(id,date)).orElseGet(()->new BranchDailyStats(new BranchDailyStatsId(id,date)));}
    private BillingDailyStats billingDay(UUID id,LocalDate date){return billingDaily.findById(new BillingDailyStatsId(id,date)).orElseGet(()->new BillingDailyStats(new BillingDailyStatsId(id,date)));}

    @Override @Transactional
    public void branchCreated(BranchCreatedEvent event){
        if(!markProcessed(event.eventId())) return;
        BranchSummary summary=branches.findById(event.branchId()).orElseGet(BranchSummary::new);
        summary.setBranchId(event.branchId());
        summary.setBranchName(event.branchName());
        branches.save(summary);
    }

    @Override @Transactional
    public void doctorRegistered(DoctorRegisteredEvent event){if(!markProcessed(event.eventId()))return; BranchSummary b=branch(event.branchId(),event.branchName());b.setDoctorCount(b.getDoctorCount()+1);branches.save(b);
        DoctorWorkload d=doctors.findById(event.doctorId()).orElseGet(DoctorWorkload::new);d.setDoctorId(event.doctorId());d.setDoctorName(event.name());d.setBranchId(event.branchId());doctors.save(d);}

    @Override @Transactional
    public void nurseRegistered(NurseRegisteredEvent event){if(!markProcessed(event.eventId()))return; BranchSummary b=branch(event.branchId(),event.branchName());b.setNurseCount(b.getNurseCount()+1);branches.save(b);
        NurseWorkload n=nurses.findById(event.nurseId()).orElseGet(NurseWorkload::new);n.setNurseId(event.nurseId());n.setNurseName(event.name());n.setBranchId(event.branchId());nurses.save(n);}

    @Override @Transactional
    public void branchUpdated(BranchUpdatedEvent event){if(!markProcessed(event.eventId()))return; BranchSummary b=branches.findById(event.branchId()).orElseGet(BranchSummary::new);b.setBranchId(event.branchId());b.setBranchName(event.branchName());branches.save(b);for(DoctorWorkload d:doctors.findAllByBranchId(event.branchId())){d.setBranchId(event.branchId());doctors.save(d);}for(NurseWorkload n:nurses.findAllByBranchId(event.branchId())){n.setBranchId(event.branchId());nurses.save(n);} }

    @Override @Transactional
    public void patientRegistered(PatientRegisteredEvent event){if(!markProcessed(event.eventId()))return; admissions.save(new PatientAdmission(event.patientId(),event.branchId(),event.occurredAt()));
        BranchSummary b=branch(event.branchId(),event.branchName());b.setActivePatientCount(b.getActivePatientCount()+1);b.setTotalPatientsHandled(b.getTotalPatientsHandled()+1);branches.save(b);
        if(event.doctorId()!=null){DoctorWorkload d=doctors.findById(event.doctorId()).orElseGet(DoctorWorkload::new);d.setDoctorId(event.doctorId());d.setBranchId(event.branchId());d.setActivePatientCount(d.getActivePatientCount()+1);d.setTotalPatientsHandled(d.getTotalPatientsHandled()+1);doctors.save(d);} 
        if(event.nurseId()!=null){NurseWorkload n=nurses.findById(event.nurseId()).orElseGet(NurseWorkload::new);n.setNurseId(event.nurseId());n.setBranchId(event.branchId());n.setActivePatientCount(n.getActivePatientCount()+1);n.setTotalPatientsHandled(n.getTotalPatientsHandled()+1);nurses.save(n);} 
        BranchDailyStats day=branchDay(event.branchId(),event.occurredAt().atZone(ZoneOffset.UTC).toLocalDate());day.setPatientsAdmitted(day.getPatientsAdmitted()+1);branchDaily.save(day);}

    @Override @Transactional
    public void patientDischarged(PatientDischargedEvent event){if(!markProcessed(event.eventId()))return; PatientAdmission admission=admissions.findById(event.patientId()).orElse(null);
        if(admission!=null){double hours=ChronoUnit.SECONDS.between(admission.getAdmittedAt(),event.dischargedAt())/3600.0;if(hours<0)hours=0;stays.save(new LengthOfStayRecord(event.branchId(),event.patientId(),admission.getAdmittedAt(),event.dischargedAt(),hours));}
        BranchSummary b=branch(event.branchId(),null);b.setActivePatientCount(Math.max(0,b.getActivePatientCount()-1));branches.save(b);
        if(event.doctorId()!=null){DoctorWorkload d=doctors.findById(event.doctorId()).orElse(null);if(d!=null){d.setActivePatientCount(Math.max(0,d.getActivePatientCount()-1));doctors.save(d);}}
        if(event.nurseId()!=null){NurseWorkload n=nurses.findById(event.nurseId()).orElse(null);if(n!=null){n.setActivePatientCount(Math.max(0,n.getActivePatientCount()-1));nurses.save(n);}}
        BranchDailyStats day=branchDay(event.branchId(),event.dischargedAt().atZone(ZoneOffset.UTC).toLocalDate());day.setPatientsDischarged(day.getPatientsDischarged()+1);branchDaily.save(day);}

    @Override @Transactional
    public void billingStatusUpdated(BillingStatusUpdatedEvent event){if(!markProcessed(event.eventId()))return; LocalDate date=event.occurredAt().atZone(ZoneOffset.UTC).toLocalDate();BranchSummary b=branch(event.branchId(),event.branchName());BillingDailyStats day=billingDay(event.branchId(),date);BigDecimal amount=event.totalFees()==null?BigDecimal.ZERO:event.totalFees();
        if("PAID".equalsIgnoreCase(event.status())){b.setRevenueCollected(b.getRevenueCollected().add(amount));b.setPendingAmount(b.getPendingAmount().subtract(amount).max(BigDecimal.ZERO));branches.save(b);day.setPaidCount(day.getPaidCount()+1);day.setTotalPaid(day.getTotalPaid().add(amount));BranchDailyStats bd=branchDay(event.branchId(),date);bd.setRevenueCollected(bd.getRevenueCollected().add(amount));branchDaily.save(bd);} 
        else if("PENDING".equalsIgnoreCase(event.status())){b.setPendingAmount(b.getPendingAmount().add(amount));branches.save(b);day.setUnpaidCount(day.getUnpaidCount()+1);day.setTotalBilled(day.getTotalBilled().add(amount));}
        billingDaily.save(day);}
}

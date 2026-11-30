package com.hm.analytics_service.service;
import com.hm.analytics_service.event.*;
public interface AnalyticsEventService {
 void branchCreated(BranchCreatedEvent event);
 void doctorRegistered(DoctorRegisteredEvent event);
 void nurseRegistered(NurseRegisteredEvent event);
 void branchUpdated(BranchUpdatedEvent event);
 void patientRegistered(PatientRegisteredEvent event);
 void patientDischarged(PatientDischargedEvent event);
 void billingStatusUpdated(BillingStatusUpdatedEvent event);
}

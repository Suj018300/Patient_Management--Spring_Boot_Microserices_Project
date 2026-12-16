package com.hm.analytics_service.service;

import com.hm.analytics_service.entity.*;
import com.hm.analytics_service.event.*;
import com.hm.analytics_service.repository.*;
import com.hm.analytics_service.service.impl.AnalyticsEventServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@org.junit.jupiter.api.extension.ExtendWith(MockitoExtension.class)
class AnalyticsEventServiceImplTest {
    @Mock ProcessedEventRepository processedEvents;
    @Mock BranchSummaryRepository branches;
    @Mock BranchDailyStatsRepository branchDaily;
    @Mock BillingDailyStatsRepository billingDaily;
    @Mock DoctorWorkloadRepository doctors;
    @Mock NurseWorkloadRepository nurses;
    @Mock PatientAdmissionRepository admissions;
    @Mock LengthOfStayRecordRepository stays;

    private AnalyticsEventServiceImpl service;
    private Instant now;

    @BeforeEach
    void setUp() {
        service = new AnalyticsEventServiceImpl(processedEvents, branches, branchDaily,
                billingDaily, doctors, nurses, admissions, stays);
        now = Instant.parse("2025-01-15T12:00:00Z");
    }

    private boolean markProcessed(UUID eventId) throws Exception {
        Method method = AnalyticsEventServiceImpl.class.getDeclaredMethod("markProcessed", UUID.class);
        method.setAccessible(true);
        return (boolean) method.invoke(service, eventId);
    }

    @Test
    void freshEventIsMarkedProcessed() throws Exception {
        UUID eventId = UUID.randomUUID();
        when(processedEvents.existsById(eventId)).thenReturn(false);
        when(processedEvents.saveAndFlush(any(ProcessedEvent.class))).thenReturn(new ProcessedEvent(eventId));

        assertTrue(markProcessed(eventId));
        verify(processedEvents).saveAndFlush(argThat(event -> event.getEventId().equals(eventId)));
    }

    @Test
    void duplicateEventIsSkipped() throws Exception {
        UUID eventId = UUID.randomUUID();
        when(processedEvents.existsById(eventId)).thenReturn(true);

        assertFalse(markProcessed(eventId));
        verify(processedEvents, never()).saveAndFlush(any());
    }

    @Test
    void processedEventRaceIsSkipped() throws Exception {
        UUID eventId = UUID.randomUUID();
        when(processedEvents.existsById(eventId)).thenReturn(false);
        doThrow(new DataIntegrityViolationException("duplicate")).when(processedEvents).saveAndFlush(any());

        assertFalse(markProcessed(eventId));
    }

    @Test
    void doctorAndNurseRegistrationIncrementCounts() {
        UUID branchId = UUID.randomUUID();
        BranchSummary summary = new BranchSummary();
        summary.setBranchId(branchId);
        when(processedEvents.existsById(any())).thenReturn(false);
        when(branches.findById(branchId)).thenReturn(Optional.of(summary));
        when(doctors.findById(any())).thenReturn(Optional.empty());
        when(nurses.findById(any())).thenReturn(Optional.empty());
        when(branches.save(any())).thenAnswer(i -> i.getArgument(0));

        UUID doctorId = UUID.randomUUID();
        service.doctorRegistered(new DoctorRegisteredEvent(UUID.randomUUID(), "DOCTOR_REGISTERED",
                now, doctorId, "Dr A", branchId, "North"));
        UUID nurseId = UUID.randomUUID();
        service.nurseRegistered(new NurseRegisteredEvent(UUID.randomUUID(), "NURSE_REGISTERED",
                now, nurseId, "Nurse A", branchId, "North"));

        assertEquals(1, summary.getDoctorCount());
        assertEquals(1, summary.getNurseCount());
        verify(doctors).save(argThat(d -> d.getDoctorId().equals(doctorId)));
        verify(nurses).save(argThat(n -> n.getNurseId().equals(nurseId)));
    }

    @Test
    void patientRegistrationIncrementsActiveAndHandledCounts() {
        UUID branchId = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();
        UUID nurseId = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        BranchSummary summary = new BranchSummary();
        summary.setBranchId(branchId);
        DoctorWorkload doctor = new DoctorWorkload();
        NurseWorkload nurse = new NurseWorkload();
        when(processedEvents.existsById(any())).thenReturn(false);
        when(branches.findById(branchId)).thenReturn(Optional.of(summary));
        when(doctors.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(nurses.findById(nurseId)).thenReturn(Optional.of(nurse));
        when(branchDaily.findById(any())).thenReturn(Optional.empty());

        service.patientRegistered(new PatientRegisteredEvent(UUID.randomUUID(), "PATIENT_REGISTERED",
                now, patientId, "Patient", branchId, "North", doctorId, nurseId));

        assertEquals(1, summary.getActivePatientCount());
        assertEquals(1, summary.getTotalPatientsHandled());
        assertEquals(1, doctor.getActivePatientCount());
        assertEquals(1, nurse.getActivePatientCount());
        verify(admissions).save(argThat(a -> a.getPatientId().equals(patientId)));
    }

    @Test
    void patientDischargeDecrementsActiveCountsAndRecordsStay() {
        UUID branchId = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();
        UUID nurseId = UUID.randomUUID();
        Instant admittedAt = now.minusSeconds(7200);
        BranchSummary summary = new BranchSummary();
        summary.setBranchId(branchId);
        summary.setActivePatientCount(1);
        DoctorWorkload doctor = new DoctorWorkload();
        doctor.setActivePatientCount(1);
        NurseWorkload nurse = new NurseWorkload();
        nurse.setActivePatientCount(1);
        when(processedEvents.existsById(any())).thenReturn(false);
        when(branches.findById(branchId)).thenReturn(Optional.of(summary));
        when(admissions.findById(patientId)).thenReturn(Optional.of(
                new PatientAdmission(patientId, branchId, admittedAt)));
        when(doctors.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(nurses.findById(nurseId)).thenReturn(Optional.of(nurse));
        when(branchDaily.findById(any())).thenReturn(Optional.empty());

        service.patientDischarged(new PatientDischargedEvent(UUID.randomUUID(), "PATIENT_DISCHARGED",
                now, patientId, "Patient", branchId, now, doctorId, nurseId));

        assertEquals(0, summary.getActivePatientCount());
        assertEquals(0, doctor.getActivePatientCount());
        assertEquals(0, nurse.getActivePatientCount());
        verify(stays).save(argThat(stay -> stay.getPatientId().equals(patientId)));
    }

    @Test
    void paidBillingMovesAmountFromPendingToCollected() {
        UUID branchId = UUID.randomUUID();
        BranchSummary summary = new BranchSummary();
        summary.setPendingAmount(new BigDecimal("100.00"));
        summary.setRevenueCollected(BigDecimal.ZERO);
        when(processedEvents.existsById(any())).thenReturn(false);
        when(branches.findById(branchId)).thenReturn(Optional.of(summary));
        when(billingDaily.findById(any())).thenReturn(Optional.empty());
        when(branchDaily.findById(any())).thenReturn(Optional.empty());

        service.billingStatusUpdated(new BillingStatusUpdatedEvent(UUID.randomUUID(),
                "BILLING_STATUS_UPDATED", now, UUID.randomUUID(), UUID.randomUUID(),
                new BigDecimal("40.00"), "PAID", branchId, "North"));

        assertEquals(0, summary.getPendingAmount().compareTo(new BigDecimal("60.00")));
        assertEquals(0, summary.getRevenueCollected().compareTo(new BigDecimal("40.00")));
    }

    @Test
    void pendingBillingAddsAmountToPending() {
        UUID branchId = UUID.randomUUID();
        BranchSummary summary = new BranchSummary();
        summary.setPendingAmount(new BigDecimal("10.00"));
        when(processedEvents.existsById(any())).thenReturn(false);
        when(branches.findById(branchId)).thenReturn(Optional.of(summary));
        when(billingDaily.findById(any())).thenReturn(Optional.empty());

        service.billingStatusUpdated(new BillingStatusUpdatedEvent(UUID.randomUUID(),
                "BILLING_STATUS_UPDATED", now, UUID.randomUUID(), UUID.randomUUID(),
                new BigDecimal("25.00"), "PENDING", branchId, "North"));

        assertEquals(0, summary.getPendingAmount().compareTo(new BigDecimal("35.00")));
    }

    @Test
    void branchCreatedInitializesSummaryAtZero() {
        UUID branchId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        when(processedEvents.existsById(eventId)).thenReturn(false);
        when(branches.findById(branchId)).thenReturn(Optional.empty());

        service.branchCreated(new BranchCreatedEvent(eventId, "BRANCH_CREATED", now, branchId, "North"));

        verify(branches).save(argThat(summary ->
                summary.getBranchId().equals(branchId)
                        && "North".equals(summary.getBranchName())
                        && summary.getDoctorCount() == 0
                        && summary.getNurseCount() == 0
                        && summary.getActivePatientCount() == 0));
    }
}

package com.gal.afiliaciones.application.service.affiliate.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import com.gal.afiliaciones.application.service.affiliate.AffiliateService;
import com.gal.afiliaciones.application.service.affiliate.ScheduleInterviewWebService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.DateInterviewWeb;
import com.gal.afiliaciones.domain.model.Retirement;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationCancellationTimerRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.retirement.RetirementRepository;
import com.gal.afiliaciones.infrastructure.dto.affiliate.TemplateSendEmailsDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;


class ScheduledTimersAffiliationsServiceImplTest {

    private SendEmails sendEmails;
    private SimpMessagingTemplate messagingTemplate;
    private AffiliateRepository iAffiliateRepository;
    private ScheduleInterviewWebService scheduleInterviewWebService;
    private IAffiliationCancellationTimerRepository timerRepository;
    private AffiliateMercantileRepository affiliateMercantileRepository;
    private IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;
    private RetirementRepository retirementRepository;
    private IUserPreRegisterRepository userPreRegisterRepository;
    private CollectProperties properties;
    private AffiliateService affiliateService;

    private ScheduledTimersAffiliationsServiceImpl service;

    @BeforeEach
    void setup() {
        sendEmails = mock(SendEmails.class);
        messagingTemplate = mock(SimpMessagingTemplate.class);
        iAffiliateRepository = mock(AffiliateRepository.class);
        scheduleInterviewWebService = mock(ScheduleInterviewWebService.class);
        timerRepository = mock(IAffiliationCancellationTimerRepository.class);
        affiliateMercantileRepository = mock(AffiliateMercantileRepository.class);
        repositoryAffiliation = mock(IAffiliationEmployerDomesticServiceIndependentRepository.class);
        retirementRepository = mock(RetirementRepository.class);
        userPreRegisterRepository = mock(IUserPreRegisterRepository.class);
        properties = mock(CollectProperties.class);
        affiliateService = mock(AffiliateService.class);

        service = new ScheduledTimersAffiliationsServiceImpl(
                sendEmails,
                messagingTemplate,
                iAffiliateRepository,
                scheduleInterviewWebService,
                timerRepository,
                affiliateMercantileRepository,
                repositoryAffiliation,
                retirementRepository,
                userPreRegisterRepository,
                properties,
                affiliateService
        );
    }

    @Test
    void testSendNotifications_sendsMessagesAndEmails() {
        DateInterviewWeb interview = new DateInterviewWeb();
        interview.setDay(LocalDate.now());
        interview.setHourStart(LocalTime.now().plusMinutes(10));
        interview.setTokenInterview("token123");
        interview.setIdAffiliate("affiliateId");

        when(scheduleInterviewWebService.listScheduleInterviewWeb()).thenReturn(List.of(interview));

        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();
        affiliateMercantile.setNumberIdentification("numId");
        affiliateMercantile.setTypeDocumentIdentification("typeId");
        affiliateMercantile.setFiledNumber("fileNum");

        Affiliate affiliate = new Affiliate();
        affiliate.setDocumentNumber("numId");

        UserMain userMain = new UserMain();

        when(affiliateMercantileRepository.findOne(Mockito.<Specification<AffiliateMercantile>>any())).thenReturn(Optional.of(affiliateMercantile));
        when(iAffiliateRepository.findOne(Mockito.<Specification<Affiliate>>any())).thenReturn(Optional.of(affiliate));
        when(userPreRegisterRepository.findOne(Mockito.<Specification<UserMain>>any())).thenReturn(Optional.of(userMain));

        doNothing().when(sendEmails).reminderInterviewWeb(any());

        service.sendNotifications();

        verify(messagingTemplate).convertAndSend(startsWith("/notificationInterviewWeb/"), contains("Tienes una reunion"));
        verify(sendEmails).reminderInterviewWeb(any(TemplateSendEmailsDTO.class));
    }

    @Test
    void testSendNotifications_affiliationNotFound_throwsAffiliationError() {
        DateInterviewWeb interview = new DateInterviewWeb();
        interview.setDay(LocalDate.now());
        interview.setHourStart(LocalTime.now().plusMinutes(10));
        interview.setTokenInterview("token123");
        interview.setIdAffiliate("affiliateId");

        when(scheduleInterviewWebService.listScheduleInterviewWeb()).thenReturn(List.of(interview));

        when(affiliateMercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());
        when(iAffiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> service.sendNotifications());
        verify(sendEmails, never()).reminderInterviewWeb(any());
    }

    @Test
    void testSendNotifications_userNotFound_throwsAffiliationError() {
        DateInterviewWeb interview = new DateInterviewWeb();
        interview.setDay(LocalDate.now());
        interview.setHourStart(LocalTime.now().plusMinutes(10));
        interview.setTokenInterview("token123");
        interview.setIdAffiliate("affiliateId");

        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();
        affiliateMercantile.setNumberIdentification("numId");
        affiliateMercantile.setTypeDocumentIdentification("typeId");
        affiliateMercantile.setFiledNumber("fileNum");

        Affiliate affiliate = new Affiliate();
        affiliate.setDocumentNumber("numId");

        when(scheduleInterviewWebService.listScheduleInterviewWeb()).thenReturn(List.of(interview));
        when(affiliateMercantileRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliateMercantile));
        when(iAffiliateRepository.findOne(any(Specification.class))).thenReturn(Optional.of(affiliate));
        when(userPreRegisterRepository.findOne(any(Specification.class))).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> service.sendNotifications());
        verify(sendEmails, never()).reminderInterviewWeb(any());
    }

    @Test
    void testRetirement_processesRetirements() {
        Retirement retirement = new Retirement();
        retirement.setRetirementDate(LocalDate.now());
        retirement.setAffiliationType(Constant.TYPE_AFFILLATE_DEPENDENT);
        retirement.setAffiliationSubType(Constant.BONDING_TYPE_DEPENDENT);
        retirement.setIdAffiliate(1L);

        Affiliate affiliate = new Affiliate();
        affiliate.setIdAffiliate(1L);
        affiliate.setFiledNumber("fileNum");
        affiliate.setAffiliationType(Constant.TYPE_AFFILLATE_DEPENDENT);
        affiliate.setAffiliationSubType(Constant.BONDING_TYPE_DEPENDENT);

        Affiliation affiliation = new Affiliation();
        affiliation.setFiledNumber("fileNum");

        when(retirementRepository.findAll()).thenReturn(List.of(retirement));
        when(iAffiliateRepository.findByIdAffiliate(1L)).thenReturn(Optional.of(affiliate));
        when(repositoryAffiliation.findByFiledNumber("fileNum")).thenReturn(Optional.of(affiliation));
        when(affiliateMercantileRepository.findByFiledNumber("fileNum")).thenReturn(Optional.empty());
        when(affiliateService.getEmployerSize(1)).thenReturn(1L);

        service.retirement();

        assertTrue(affiliate.getAffiliationCancelled());
        assertEquals(Constant.AFFILIATION_STATUS_INACTIVE, affiliate.getAffiliationStatus());
        assertEquals(Constant.NOVELTY_TYPE_RETIREMENT, affiliate.getNoveltyType());
        assertEquals(LocalDate.now(), affiliate.getRetirementDate());
        assertEquals(Constant.NOVELTY_TYPE_RETIREMENT, affiliation.getStageManagement());

        verify(iAffiliateRepository).save(affiliate);
        verify(repositoryAffiliation, atLeastOnce()).save(affiliation);
    }

    @Test
    void testExpireTimeRegularizationAffiliation_suspendsAffiliationsAndMercantiles() {
        Affiliation affiliation = new Affiliation();
        affiliation.setFiledNumber("fileNum");
        List<Affiliation> affiliations = List.of(affiliation);

        AffiliateMercantile mercantile = new AffiliateMercantile();
        mercantile.setFiledNumber("fileNum");
        List<AffiliateMercantile> mercantiles = List.of(mercantile);

        Affiliate affiliateToSuspend = new Affiliate();

        when(properties.getLimitUploadDocumentsRegularization()).thenReturn(1L);
        when(repositoryAffiliation.findAll(any(Specification.class))).thenReturn(affiliations);
        when(affiliateMercantileRepository.findAll(any(Specification.class))).thenReturn(mercantiles);
        when(iAffiliateRepository.findByFiledNumber("fileNum")).thenReturn(Optional.of(affiliateToSuspend));

        service.expireTimeRegularizationAffiliation();

        assertTrue(affiliateToSuspend.getAffiliationCancelled());
        verify(iAffiliateRepository, times(2)).save(affiliateToSuspend);
        verify(repositoryAffiliation).save(affiliation);
        verify(affiliateMercantileRepository).save(mercantile);
    }

    @Test
    void testSendNotification_returnsTrueForCorrectTimeWindow() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dateNow = now.plusMinutes(10);

        java.lang.reflect.Method method = ScheduledTimersAffiliationsServiceImpl.class.getDeclaredMethod("sendNotification", LocalDateTime.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(service, dateNow);

        assertTrue(result);
    }

    @Test
    void testSendNotification_returnsFalseForOutsideTimeWindow() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dateNow = now.plusMinutes(5);

        java.lang.reflect.Method method = ScheduledTimersAffiliationsServiceImpl.class.getDeclaredMethod("sendNotification", LocalDateTime.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(service, dateNow);

        assertFalse(result);
    }

    @Test
    void testDeleteRequestAffiliation_deletesOldAffiliationsAndMercantiles() {
        Affiliation affiliation = new Affiliation();
        affiliation.setDateRequest(LocalDateTime.now().minusDays(8).toString());

        AffiliateMercantile mercantile = new AffiliateMercantile();
        mercantile.setDateCreateAffiliate(LocalDate.now().minusDays(8));

        when(repositoryAffiliation.findAll(any(Specification.class))).thenReturn(List.of(affiliation));
        when(affiliateMercantileRepository.findAll(any(Specification.class))).thenReturn(List.of(mercantile));

        service.deleteRequestAffiliation();

        verify(repositoryAffiliation).delete(affiliation);
        verify(affiliateMercantileRepository).delete(mercantile);
    }
}
package com.epam.service.impl.messaging;

import com.epam.service.TrainerTrainingSummaryService;
import com.epam.service.TrainingService;
import com.epam.service.impl.mapper.TrainingMapper;
import com.epam.service.messaging.command.TrainingActionCommand;
import com.epam.service.messaging.command.TrainingActionResultEvent;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.jms.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TrainingActionConsumerImplTest {
    @Mock
    private TrainingService trainingService;

    @Mock
    private TrainerTrainingSummaryService trainerTrainingSummaryService;

    @Mock
    private MessageConverter messageConverter;

    @Mock
    private TrainingMapper trainingMapper;

    @Mock
    private Session session;

    @Mock
    private Message inbound;

    @Mock
    private Destination replyDest;

    @Mock
    private MessageProducer producer;

    @Mock
    private Message replyMessage;

    @Captor
    private ArgumentCaptor<TrainingActionResultEvent> eventCaptor;

    @InjectMocks
    private TrainingActionConsumerImpl consumer;

    private SecretKey key;
    private String secretB64;
    private final String issuer = "test-issuer";
    private final String audience = "test-audience";

    @BeforeEach
    void setUp() throws Exception {
        key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        secretB64 = Base64.getEncoder().encodeToString(key.getEncoded());
        ReflectionTestUtils.setField(consumer, "secretB64", secretB64);
        ReflectionTestUtils.setField(consumer, "issuer", issuer);
        ReflectionTestUtils.setField(consumer, "audience", audience);

        when(inbound.getJMSReplyTo()).thenReturn(replyDest);
        when(session.createProducer(replyDest)).thenReturn(producer);
        when(messageConverter.toMessage(any(), eq(session))).thenReturn(replyMessage);
    }

    @Test
    void happyPath_validJwt_internalScope_sendsReplyToJmsReplyTo_withSameCorrelationId() throws Exception {
        String token = jwtWithScope("internal", issuer, audience, null);
        when(inbound.getStringProperty("Authorization")).thenReturn("Bearer " + token);
        when(inbound.getJMSCorrelationID()).thenReturn("corr-123");

        when(trainingService.handleActionRequest(any())).thenReturn(TrainingService.HandleActionRequestResult.ADDED);
        when(trainingMapper.mapActionRequestResult(TrainingService.HandleActionRequestResult.ADDED))
                .thenReturn(TrainingActionResultEvent.Result.ADDED);

        consumer.onCommand(sampleCmd(), session, inbound);

        verify(session).createProducer(replyDest);
        verify(producer).send(replyMessage);

        verify(replyMessage).setJMSCorrelationID("corr-123");

        verify(trainingMapper).toRequest(any());
        verify(trainingService).handleActionRequest(any());
        verify(trainingMapper).mapActionRequestResult(TrainingService.HandleActionRequestResult.ADDED);
        verifyNoMoreInteractions(trainingService, trainingMapper);
    }

    @Test
    void missingAuthorizationHeader_throwsSecurityException() throws JMSException {
        when(inbound.getStringProperty("Authorization")).thenReturn(null);

        assertThatThrownBy(() -> consumer.onCommand(sampleCmd(), session, inbound))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("Missing Authorization");

        verifyNoInteractions(trainingService, trainingMapper, session, messageConverter);
    }

    @Test
    void wrongPrefix_throwsSecurityException() throws JMSException {
        when(inbound.getStringProperty("Authorization")).thenReturn("Token abc");

        assertThatThrownBy(() -> consumer.onCommand(sampleCmd(), session, inbound))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("Missing Authorization");

        verifyNoInteractions(trainingService, trainingMapper, session, messageConverter);
    }

    @Test
    void invalidJwt_wrongIssuer_throwsSecurityException() throws JMSException {
        String bad = jwtWithScope("internal", "other-issuer", audience, null);
        when(inbound.getStringProperty("Authorization")).thenReturn("Bearer " + bad);

        assertThatThrownBy(() -> consumer.onCommand(sampleCmd(), session, inbound))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("Invalid JWT");

        verifyNoInteractions(trainingService, trainingMapper, session, messageConverter);
    }

    @Test
    void invalidScope_notInternal_throwsSecurityException() throws JMSException {
        String token = jwtWithScope("external", issuer, audience, null);
        when(inbound.getStringProperty("Authorization")).thenReturn("Bearer " + token);

        assertThatThrownBy(() -> consumer.onCommand(sampleCmd(), session, inbound))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("Forbidden: wrong scope");

        verifyNoInteractions(trainingService, trainingMapper, session, messageConverter);
    }

    @Test
    void replyUsesJmsReplyTo_andMessageConverterIsUsed() throws Exception {
        String token = jwtWithScope("internal", issuer, audience, null);
        when(inbound.getStringProperty("Authorization")).thenReturn("Bearer " + token);
        when(inbound.getJMSCorrelationID()).thenReturn("corr-XYZ");

        when(trainingService.handleActionRequest(any())).thenReturn(TrainingService.HandleActionRequestResult.DELETED);
        when(trainingMapper.mapActionRequestResult(TrainingService.HandleActionRequestResult.DELETED))
                .thenReturn(TrainingActionResultEvent.Result.DELETED);

        consumer.onCommand(sampleCmd(), session, inbound);

        verify(messageConverter).toMessage(any(TrainingActionResultEvent.class), eq(session));
        verify(session).createProducer(replyDest);
        verify(replyMessage).setJMSCorrelationID("corr-XYZ");
        verify(producer).send(replyMessage);
    }

    @Test
    void happyPath_conflicted_setsMessage_ThereIsOverlap() throws Exception {
        String token = jwtWithScope("internal", issuer, audience, null);
        when(inbound.getStringProperty("Authorization")).thenReturn("Bearer " + token);
        when(inbound.getJMSCorrelationID()).thenReturn("corr-456");

        when(trainingService.handleActionRequest(any()))
                .thenReturn(TrainingService.HandleActionRequestResult.CONFLICTED);
        when(trainingMapper.mapActionRequestResult(TrainingService.HandleActionRequestResult.CONFLICTED))
                .thenReturn(TrainingActionResultEvent.Result.CONFLICTED);

        when(messageConverter.toMessage(eventCaptor.capture(), eq(session))).thenReturn(replyMessage);

        consumer.onCommand(sampleCmd(), session, inbound);

        TrainingActionResultEvent ev = eventCaptor.getValue();
        org.assertj.core.api.Assertions.assertThat(ev.getMessage()).isEqualTo("There is overlap");
        org.assertj.core.api.Assertions.assertThat(ev.getResult())
                .isEqualTo(TrainingActionResultEvent.Result.CONFLICTED);
        org.assertj.core.api.Assertions.assertThat(ev.getCorrelationId()).isEqualTo("corr-123");
    }

    @Test
    void happyPath_notFound_setsMessage_TrainingNotFound() throws Exception {
        String token = jwtWithScope("internal", issuer, audience, null);
        when(inbound.getStringProperty("Authorization")).thenReturn("Bearer " + token);
        when(inbound.getJMSCorrelationID()).thenReturn("corr-789");

        when(trainingService.handleActionRequest(any()))
                .thenReturn(TrainingService.HandleActionRequestResult.NOT_FOUND);
        when(trainingMapper.mapActionRequestResult(TrainingService.HandleActionRequestResult.NOT_FOUND))
                .thenReturn(TrainingActionResultEvent.Result.NOT_FOUND);

        when(messageConverter.toMessage(eventCaptor.capture(), eq(session))).thenReturn(replyMessage);

        consumer.onCommand(sampleCmd(), session, inbound);

        TrainingActionResultEvent ev = eventCaptor.getValue();
        org.assertj.core.api.Assertions.assertThat(ev.getMessage()).isEqualTo("Training not found");
        org.assertj.core.api.Assertions.assertThat(ev.getResult())
                .isEqualTo(TrainingActionResultEvent.Result.NOT_FOUND);
    }

    private String jwtWithScope(String scope, String customIssuer, String customAudience, Date expPlus) {
        return Jwts.builder()
                .setIssuer(customIssuer)
                .setAudience(customAudience)
                .setSubject("trainings-crm")
                .claim("scope", scope)
                .setId(UUID.randomUUID().toString())
                .setIssuedAt(new Date())
                .setExpiration(expPlus != null ? expPlus : new Date(System.currentTimeMillis() + 5 * 60_000))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    private TrainingActionCommand sampleCmd() {
        var cmd = new TrainingActionCommand();
        cmd.setCorrelationId("corr-123");
        cmd.setActionType(TrainingActionCommand.ActionType.ADD);
        cmd.setTrainerUsername("john");
        cmd.setTrainerFirstName("John");
        cmd.setTrainerLastName("Smith");
        cmd.setTrainerActive(true);
        cmd.setStartDate(LocalDateTime.of(2025, 9, 1, 10, 0));
        cmd.setDuration(90);
        return cmd;
    }
}


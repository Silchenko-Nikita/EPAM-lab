package com.epam.service.impl.messaging;

import com.epam.config.JmsConfig;
import com.epam.service.TrainerTrainingSummaryService;
import com.epam.service.messaging.TrainingActionConsumer;
import com.epam.service.TrainingService;
import com.epam.service.messaging.command.TrainingActionCommand;
import com.epam.service.messaging.command.TrainingActionResultEvent;
import com.epam.service.impl.mapper.TrainingMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.jms.Destination;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.Session;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;

@Service
@RequiredArgsConstructor
public class TrainingActionConsumerImpl implements TrainingActionConsumer {
    private final TrainingService trainingService;
    private final TrainerTrainingSummaryService trainerTrainingSummaryService;
    private final MessageConverter messageConverter;
    private final TrainingMapper trainingMapper;

    @Override
    @JmsListener(destination = JmsConfig.TRAINING_ACTION_CMD_Q, concurrency = "3-16")
    @Transactional
    public void onCommand(TrainingActionCommand cmd, Session session, Message inbound) throws JMSException {
        String auth = inbound.getStringProperty("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            throw new SecurityException("Missing Authorization header");
        }
        String token = auth.substring("Bearer ".length()).trim();

        try {
            var parser = Jwts.parserBuilder()
                    .setSigningKey(key())
                    .requireIssuer(issuer)
                    .requireAudience(audience)
                    .build();

            Claims claims = parser.parseClaimsJws(token).getBody();

            if (!"internal".equals(claims.get("scope"))) {
                throw new SecurityException("Forbidden: wrong scope");
            }

        } catch (JwtException e) {
            throw new SecurityException("Invalid JWT: " + e.getMessage(), e);
        }

        var dto = trainingMapper.toRequest(cmd);
        var result = trainingService.handleActionRequest(dto);

        if (result == TrainingService.HandleActionRequestResult.ADDED ||
            result == TrainingService.HandleActionRequestResult.DELETED) {
            trainerTrainingSummaryService.handleActionRequest(dto);
        }

        var event = new TrainingActionResultEvent();
        event.setCorrelationId(cmd.getCorrelationId());
        event.setResult(trainingMapper.mapActionRequestResult(result));
        event.setMessage(humanMessage(result));

        Destination replyTo = inbound.getJMSReplyTo();
        try {
            if (replyTo != null) {
                var reply = messageConverter.toMessage(event, session);
                reply.setJMSCorrelationID(inbound.getJMSCorrelationID());
                session.createProducer(replyTo).send(reply);
            }
        } catch (Exception ignored) {}
    }

    private String humanMessage(TrainingService.HandleActionRequestResult r) {
        return switch (r) {
            case CONFLICTED -> "There is overlap";
            case NOT_FOUND  -> "Training not found";
            default         -> "";
        };
    }

    @Value("${security.jwt.secret}")   private String secretB64;
    @Value("${security.jwt.issuer}")   private String issuer;
    @Value("${security.jwt.audience}") private String audience;
    private javax.crypto.SecretKey key() {
        return Keys.hmacShaKeyFor(Base64.getDecoder().decode(secretB64));
    }
}

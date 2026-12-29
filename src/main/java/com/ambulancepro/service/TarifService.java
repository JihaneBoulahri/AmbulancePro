package com.ambulancepro.service;

import com.ambulancepro.domain.DemandeTransport;
import com.ambulancepro.domain.PositionTransport;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Price of one transport, fixed when it is planned and summed by the invoice. */
@Service
public class TarifService {

    static final BigDecimal ASSIS = new BigDecimal("45.00");
    static final BigDecimal ALLONGE = new BigDecimal("75.00");
    static final BigDecimal PAR_APPAREILLAGE = new BigDecimal("15.00");
    static final BigDecimal MAJORATION_URGENCE = new BigDecimal("1.30");

    public BigDecimal montant(DemandeTransport d) {
        BigDecimal m = d.getCondition().getPosition() == PositionTransport.ALLONGE ? ALLONGE : ASSIS;
        m = m.add(PAR_APPAREILLAGE.multiply(BigDecimal.valueOf(d.getCondition().getAppareillages().size())));
        if (d.isUrgent()) {
            m = m.multiply(MAJORATION_URGENCE);
        }
        return m.setScale(2, RoundingMode.HALF_UP);
    }
}

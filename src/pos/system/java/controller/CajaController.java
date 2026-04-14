package pos.system.java.controller;

import pos.system.java.dao.CajaDAO;
import pos.system.java.model.CajaSession;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class CajaController {

    /** Retorna la sesión activa o empty si la caja está cerrada. */
    public Optional<CajaSession> getActiveSession() {
        return CajaDAO.getActiveSession();
    }

    public boolean isOpen() {
        return CajaDAO.getActiveSession().isPresent();
    }

    /** Abre una nueva sesión de caja. */
    public CajaSession openCaja(BigDecimal openingAmount) {
        if (isOpen()) throw new IllegalStateException("La caja ya está abierta.");
        if (openingAmount.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("El monto de apertura no puede ser negativo.");
        return CajaDAO.openSession(openingAmount);
    }

    /** Cierra la sesión activa. */
    public void closeCaja(BigDecimal closingAmount) {
        CajaSession active = CajaDAO.getActiveSession()
                .orElseThrow(() -> new IllegalStateException("No hay sesión de caja activa."));
        if (closingAmount.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("El monto de cierre no puede ser negativo.");
        CajaDAO.closeSession(active.getId(), closingAmount);
    }

    public List<CajaSession> getAllSessions() {
        return CajaDAO.findAll();
    }
}

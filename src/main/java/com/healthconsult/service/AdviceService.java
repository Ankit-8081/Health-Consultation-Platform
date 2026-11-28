package com.healthconsult.service;

import com.healthconsult.dao.ConsultationDao;
import com.healthconsult.dao.ConsultationDaoImpl;
import com.healthconsult.exception.AppException;
import com.healthconsult.model.Advice;
import java.util.List;

/** F6: what a patient sees of their completed consultations. Private notes never reach this layer. */
public class AdviceService {

    private final ConsultationDao consultationDao;

    public AdviceService() {
        this(new ConsultationDaoImpl());
    }

    public AdviceService(ConsultationDao consultationDao) {
        this.consultationDao = consultationDao;
    }

    /** Advice, prescription and follow-up of the patient's own completed appointments, newest first. */
    public List<Advice> adviceOf(int patientId) throws AppException {
        return consultationDao.findAdviceByPatient(patientId);
    }
}

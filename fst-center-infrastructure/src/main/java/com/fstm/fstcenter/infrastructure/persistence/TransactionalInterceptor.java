package com.fstm.fstcenter.infrastructure.persistence;

import com.fstm.fstcenter.application.transaction.Transactional;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.io.Serializable;

/**
 * CDI Interceptor for managing transactions with RESOURCE_LOCAL persistence units.
 * Required for Tomcat since it doesn't support JTA.
 */
@Transactional
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
public class TransactionalInterceptor implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private EntityManager em;

    @AroundInvoke
    public Object manageTransaction(InvocationContext ctx) throws Exception {
        EntityTransaction tx = em.getTransaction();
        boolean started = false;

        try {
            if (!tx.isActive()) {
                tx.begin();
                started = true;
            }

            Object result = ctx.proceed();

            if (started && tx.isActive()) {
                tx.commit();
            }

            return result;
        } catch (Exception e) {
            if (started && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }
}

package com.mdtlabs.coreplatform;

import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;

import javax.sql.DataSource;

import org.hibernate.CallbackException;
import org.hibernate.EmptyInterceptor;
import org.hibernate.type.Type;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateProperties;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateSettings;
import org.springframework.boot.autoconfigure.orm.jpa.JpaProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.AuditContextHolder;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.entity.Audit;
import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;

@Configuration
public class AuditConfiguration {

    @Bean
    public AuthenticationFilter authenticationFilter() {
        return new AuthenticationFilter();
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(EntityManagerFactoryBuilder factory,
            DataSource dataSource, JpaProperties jpaProperties, HibernateProperties hibernateProperties) {
        Map<String, Object> properties = hibernateProperties.determineHibernateProperties(jpaProperties.getProperties(),
                new HibernateSettings());
        properties.put(Constants.HIBERNATE_EJB_INTERCEPTOR, hibernateInterceptor());
        properties.put(Constants.HIBERNATE_SESSION_FACTORY, hibernateInterceptor());
        return factory.dataSource(dataSource).properties(properties).packages(Constants.PACKAGE_CORE_PLATFORM).build();
    }

    @Bean
    public EmptyInterceptor hibernateInterceptor() {

        return new EmptyInterceptor() {

            private Map<String, List<Audit>> insertAudit = new HashMap<>();
            private List<Audit> updateAudit = new ArrayList<>();

            @Override
            public boolean onLoad(Object entity, Serializable id, Object[] state, String[] propertyNames,
                    Type[] types) {
                return false;
            }

            @Override
            public boolean onSave(Object entity, Serializable id, Object[] state, String[] propertyNames, Type[] types)
                    throws CallbackException {
                Audit audit = new Audit();
                if (entity.getClass().getSimpleName().equals(Constants.AUDIT)) {
                    return false;
                } else {
                    try {
                        createAudit(entity, audit);
                    } catch (IllegalAccessException | InvocationTargetException e) {
                        Logger.logError(e);
                    }
                }
                return true;
            }

            /**
             * This method is used to set the audit values.
             *
             * @param entity - entity to be audited
             * @param audit  - audit entity
             * @throws IllegalAccessException
             * @throws InvocationTargetException
             */
            private void createAudit(Object entity, Audit audit)
                    throws IllegalAccessException, InvocationTargetException {
                if (!entity.getClass().getSimpleName().equals(Constants.AUDIT)) {
                    Class userClass = entity.getClass();
                    Method[] userClassMethods = userClass.getMethods();
                    List<Audit> auditListToBeSaved = new ArrayList<>();
                    for (int userMethod = Constants.ZERO; userMethod < userClassMethods.length; userMethod++) {
                        Method userClassMethod = userClassMethods[userMethod];
                        if (userClassMethod.getName().startsWith(Constants.GET)
                                && ((userClassMethod.getParameterTypes()).length == Constants.ZERO)
                                && (!(userClassMethod.getName().equals(Constants.GET_CLASS)))) {
                            Object userClassValue;
                            userClassValue = userClassMethod.invoke(entity, null);
                            if (userClassValue != null) {
                                audit.setAction(Constants.CREATE.toUpperCase());
                                audit.setColumnName(userClassMethod.getName().substring(Constants.NUMBER_THREE));
                                audit.setEntity(entity.getClass().getSimpleName());
                                audit.setNewValue(userClassValue.toString());
                                auditListToBeSaved.add(audit);
                            }
                        }
                    }
                    if (null == insertAudit.get(entity.getClass().getSimpleName())) {
                        insertAudit.put(entity.getClass().getSimpleName(), auditListToBeSaved);
                    } else {
                        insertAudit.get(entity.getClass().getSimpleName()).addAll(auditListToBeSaved);
                    }
                }

            }

            @Override
            public boolean onFlushDirty(Object entity, Serializable id, Object[] currentState, Object[] previousState,
                    String[] propertyNames, Type[] types) {
                List<Audit> updateAuditListToBeSaved = new ArrayList<>();
                for (int iterator = Constants.ZERO; iterator < currentState.length; iterator++) {
                    if (!Objects.deepEquals(currentState[iterator], previousState[iterator])
                            && Objects.nonNull(currentState[iterator])
                            && (Objects.nonNull(currentState[iterator]) && Objects.nonNull(previousState[iterator]))) {
                        Audit audit = new Audit();
                        audit.setAction(Constants.UPDATE.toUpperCase());
                        audit.setColumnName(propertyNames[iterator]);
                        audit.setEntity(entity.getClass().getSimpleName());
                        audit.setOldValue(previousState[iterator].toString());
                        audit.setNewValue(currentState[iterator].toString());
                        audit.setEntityId(Long.valueOf(id.toString()));
                        updateAuditListToBeSaved.add(audit);
                    }
                }
                updateAudit.addAll(updateAuditListToBeSaved);
                return true;
            }

            @Override
            public void preFlush(Iterator iterator) {
                if (!insertAudit.isEmpty()) {
                    while (iterator.hasNext()) {
                        long entityId = 0;
                        Object obj = iterator.next();
                        if (obj instanceof BaseEntity baseEntity
                                && (null != insertAudit.get(obj.getClass().getSimpleName()))) {
                            entityId = baseEntity.getId();
                            for (Audit audit : insertAudit.get(obj.getClass().getSimpleName())) {
                                audit.setEntityId(entityId);
                            }
                        }
                    }
                }
            }

            @Override
            public void postFlush(Iterator iterator) {
                try {
                    if (!insertAudit.isEmpty()) {
                        for (Entry<String, List<Audit>> key : insertAudit.entrySet()) {
                            authenticationFilter().commonRepository.saveAll(key.getValue());
                        }
                    }
                    if (!updateAudit.isEmpty()) {
                        authenticationFilter().commonRepository.saveAll(updateAudit);
                        AuditContextHolder.clear();
                    }
                } finally {
                    updateAudit.clear();
                    insertAudit.clear();
                }
            }
        };
    }
}

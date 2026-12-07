package net.montaki.examendesignpatterns.aspects;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.DeclarePrecedence;

@Aspect
@DeclarePrecedence("ma.enset.aspects.JournalisationAspect, ma.enset.aspects.SecuriteAspect")
public class SecuriteAspect {
    @Before("""
            execution(void ma.enset.model.Expedition.expedier())
            || execution(void ma.enset.model.Expedition.confirmerLivraison())
            """)
    public void verifierRole() {
        if (ContexteUtilisateur.roleCourant() != Role.AGENT) {
            throw new SecurityException("Le rôle AGENT est requis");
        }
    }
}

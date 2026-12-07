package net.montaki.examendesignpatterns.aspects;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.DeclarePrecedence;

@Aspect
@DeclarePrecedence("""
        net.montaki.examendesignpatterns.aspects.JournalisationAspect,
        net.montaki.examendesignpatterns.aspects.SecuriteAspect
        """)
public class SecuriteAspect {
    @Before("""
            execution(void net.montaki.examendesignpatterns.model.Expedition.expedier())
            || execution(void net.montaki.examendesignpatterns.model.Expedition.confirmerLivraison())
            """)
    public void verifierRole() {
        if (ContexteUtilisateur.roleCourant() != Role.AGENT) {
            throw new SecurityException("Le rôle AGENT est requis");
        }
    }
}

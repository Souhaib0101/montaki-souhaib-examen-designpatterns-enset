package net.montaki.examendesignpatterns.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

@Aspect
public class JournalisationAspect {
    @Around("""
            execution(* net.montaki.examendesignpatterns.model..*.*(..))
            || execution(* net.montaki.examendesignpatterns.strategy..*.*(..))
            || execution(* net.montaki.examendesignpatterns.legacy..*.*(..))
            || execution(* net.montaki.examendesignpatterns.adapter..*.*(..))
            || execution(* net.montaki.examendesignpatterns.state..*.*(..))
            || execution(* net.montaki.examendesignpatterns.observer..*.*(..))
            || execution(* net.montaki.examendesignpatterns.decorator..*.*(..))
            """)
    public Object journaliser(ProceedingJoinPoint appel) throws Throwable {
        String methode = appel.getSignature().toShortString();
        try {
            Object resultat = appel.proceed();
            System.out.println("[LOG] " + methode + " : succès");
            return resultat;
        } catch (Throwable exception) {
            System.out.println("[LOG] " + methode + " : exception " + exception.getClass().getSimpleName());
            throw exception;
        }
    }
}

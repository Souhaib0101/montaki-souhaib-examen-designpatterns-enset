package net.montaki.examendesignpatterns.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

@Aspect
public class JournalisationAspect {
    @Around("""
            execution(* ma.enset.model..*.*(..))
            || execution(* ma.enset.strategy..*.*(..))
            || execution(* ma.enset.legacy..*.*(..))
            || execution(* ma.enset.adapter..*.*(..))
            || execution(* ma.enset.state..*.*(..))
            || execution(* ma.enset.observer..*.*(..))
            || execution(* ma.enset.decorator..*.*(..))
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

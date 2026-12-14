package spring.sio.resmat.forms;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InscriptionFormTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private InscriptionForm formulaireValide() {
        InscriptionForm form = new InscriptionForm();
        form.setPrenom("Jean");
        form.setNom("Dupont");
        form.setEmail("jean.dupont@exemple.fr");
        form.setMotDePasse("motdepasse1");
        form.setConfirmation("motdepasse1");
        form.setCaptcha("AB3K7");
        return form;
    }

    @Test
    void unFormulaireCompletEstValide() {
        assertTrue(validator.validate(formulaireValide()).isEmpty());
    }

    @Test
    void lesChampsVidesSontRefuses() {
        // 6 champs obligatoires : 6 erreurs
        assertEquals(6, validator.validate(new InscriptionForm()).size());
    }

    @Test
    void unEmailInvalideEstRefuse() {
        InscriptionForm form = formulaireValide();
        form.setEmail("pas-un-email");
        assertEquals(1, validator.validate(form).size());
    }

    @Test
    void unMotDePasseTropCourtEstRefuse() {
        InscriptionForm form = formulaireValide();
        form.setMotDePasse("court");
        assertEquals(1, validator.validate(form).size());
    }

    @Test
    void unCaptchaVideEstRefuse() {
        InscriptionForm form = formulaireValide();
        form.setCaptcha("");
        assertEquals(1, validator.validate(form).size());
    }
}

package com.ci.medhead.model.dao;

public enum Specialty {
    // Anesthésie
    ANESTHESIE(SpecialtyGroup.ANESTHESIE, "Anesthésie"),
    SOINS_INTENSIFS(SpecialtyGroup.ANESTHESIE, "Soins intensifs"),

    // Oncologie clinique
    ONCOLOGIE_CLINIQUE(SpecialtyGroup.ONCOLOGIE_CLINIQUE, "Oncologie clinique"),

    // Groupe dentaire
    SPECIALITES_DENTAIRES_SUPPLEMENTAIRES(SpecialtyGroup.GROUPE_DENTAIRE, "Spécialités dentaires supplémentaires"),
    RADIOLOGIE_DENTAIRE_ET_MAXILLO_FACIALE(SpecialtyGroup.GROUPE_DENTAIRE, "Radiologie dentaire et maxillo-faciale"),
    ENDODONTIE(SpecialtyGroup.GROUPE_DENTAIRE, "Endodontie"),
    CHIRURGIE_BUCCALE_ET_MAXILLO_FACIALE(SpecialtyGroup.GROUPE_DENTAIRE, "Chirurgie buccale et maxillo-faciale"),
    PATHOLOGIE_BUCCALE_ET_MAXILLO_FACIALE(SpecialtyGroup.GROUPE_DENTAIRE, "Pathologie buccale et maxillo-faciale"),
    MEDECINE_BUCCALE(SpecialtyGroup.GROUPE_DENTAIRE, "Médecine buccale"),
    CHIRURGIE_BUCCALE(SpecialtyGroup.GROUPE_DENTAIRE, "Chirurgie buccale"),
    ORTHODONTIE(SpecialtyGroup.GROUPE_DENTAIRE, "Orthodontie"),
    DENTISTERIE_PEDIATRIQUE(SpecialtyGroup.GROUPE_DENTAIRE, "Dentisterie pédiatrique"),
    PARODONTIE(SpecialtyGroup.GROUPE_DENTAIRE, "Parodontie"),
    PROSTHODONTIE(SpecialtyGroup.GROUPE_DENTAIRE, "Prosthodontie"),
    DENTISTERIE_RESTAURATRICE(SpecialtyGroup.GROUPE_DENTAIRE, "Dentisterie restauratrice"),
    DENTISTERIE_DE_SOINS_SPECIAUX(SpecialtyGroup.GROUPE_DENTAIRE, "Dentisterie de soins spéciaux"),

    // Médecine d'urgence
    MEDECINE_URGENCE(SpecialtyGroup.MEDECINE_URGENCE, "Médecine d'urgence"),

    // Groupe de médecine générale
    MEDECINE_INTERNE_SOINS_AIGUS(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Médecine interne de soins aigus"),
    ALLERGIE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Allergie"),
    MEDECINE_AUDIOVESTIBULAIRE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Médecine audiovestibulaire"),
    CARDIOLOGIE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Cardiologie"),
    GENETIQUE_CLINIQUE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Génétique clinique"),
    NEUROPHYSIOLOGIE_CLINIQUE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Neurophysiologie clinique"),
    PHARMACOLOGIE_CLINIQUE_ET_THERAPEUTIQUE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Pharmacologie clinique et thérapeutique"),
    DERMATOLOGIE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Dermatologie"),
    ENDOCRINOLOGIE_ET_DIABETE_SUCRE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Endocrinologie et diabète sucré"),
    GASTROENTEROLOGIE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Gastroentérologie"),
    MEDECINE_GENERALE_INTERNE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Médecine générale (interne)"),
    MEDECINE_GENERALE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Médecine générale"),
    MEDECINE_GENERALE_GP_6_MOIS(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Médecine générale (GP) 6 mois"),
    MEDECINE_GENITO_URINAIRE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Médecine génito-urinaire"),
    MEDECINE_GERIATRIQUE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Médecine gériatrique"),
    MALADIES_INFECTIEUSES(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Maladies infectieuses"),
    ONCOLOGIE_MEDICALE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Oncologie médicale"),
    OPHTALMOLOGIE_MEDICALE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Ophtalmologie médicale"),
    NEUROLOGIE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Neurologie"),
    MEDECINE_DU_TRAVAIL(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Médecine du travail"),
    AUTRE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Autre"),
    MEDECINE_PALLIATIVE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Médecine palliative"),
    MEDECINE_DE_READAPTATION(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Médecine de réadaptation"),
    MEDECINE_RENALE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Médecine rénale"),
    MEDECINE_RESPIRATOIRE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Médecine respiratoire"),
    RHUMATOLOGIE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Rhumatologie"),
    MEDECINE_DU_SPORT_ET_DE_EXERCICE(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Médecine du sport et de l'exercice"),

    // Obstétrique et gynécologie
    SANTE_PUBLIQUE_SEXUELLE_ET_PROCREATIVE(SpecialtyGroup.OBSTETRIQUE_ET_GYNECOLOGIE, "Santé publique sexuelle et procréative"),

    // Groupe pédiatrique
    CARDIOLOGIE_PEDIATRIQUE(SpecialtyGroup.GROUPE_PEDIATRIQUE, "Cardiologie pédiatrique"),
    PEDIATRIE(SpecialtyGroup.GROUPE_PEDIATRIQUE, "Pédiatrie"),

    // Groupe de pathologie
    PATHOLOGIE_CHIMIQUE(SpecialtyGroup.GROUPE_PATHOLOGIE, "Pathologie chimique"),
    NEUROPATHOLOGIE_DIAGNOSTIQUE(SpecialtyGroup.GROUPE_PATHOLOGIE, "Neuropathologie diagnostique"),
    HISTOPATHOLOGIE_MEDICO_LEGALE(SpecialtyGroup.GROUPE_PATHOLOGIE, "Histopathologie médico-légale"),
    PATHOLOGIE_GENERALE(SpecialtyGroup.GROUPE_PATHOLOGIE, "Pathologie générale"),
    HEMATOLOGIE(SpecialtyGroup.GROUPE_PATHOLOGIE, "Hématologie"),
    HISTOPATHOLOGIE(SpecialtyGroup.GROUPE_PATHOLOGIE, "Histopathologie"),
    IMMUNOLOGIE(SpecialtyGroup.GROUPE_PATHOLOGIE, "Immunologie"),
    MICROBIOLOGIE_MEDICALE(SpecialtyGroup.GROUPE_PATHOLOGIE, "Microbiologie médicale"),
    PATHOLOGIE_PEDIATRIQUE_ET_PERINATALE(SpecialtyGroup.GROUPE_PATHOLOGIE, "Pathologie pédiatrique et périnatale"),
    VIROLOGIE(SpecialtyGroup.GROUPE_PATHOLOGIE, "Virologie"),

    // Groupe Pronostics et gestion de la santé/Santé communautaire
    SERVICE_SANTE_COMMUNAUTAIRE_DENTAIRE(SpecialtyGroup.GROUPE_PRONOSTICS_ET_SANTE_COMMUNAUTAIRE, "Service de santé communautaire dentaire"),
    SERVICE_SANTE_COMMUNAUTAIRE_MEDICALE(SpecialtyGroup.GROUPE_PRONOSTICS_ET_SANTE_COMMUNAUTAIRE, "Service de santé communautaire médicale"),
    SANTE_PUBLIQUE_DENTAIRE(SpecialtyGroup.GROUPE_PRONOSTICS_ET_SANTE_COMMUNAUTAIRE, "Santé publique dentaire"),
    PRATIQUE_ART_DENTAIRE(SpecialtyGroup.GROUPE_PRONOSTICS_ET_SANTE_COMMUNAUTAIRE, "Pratique de l'art dentaire"),
    SANTE_PUBLIQUE(SpecialtyGroup.GROUPE_PRONOSTICS_ET_SANTE_COMMUNAUTAIRE, "Santé publique"),

    // Groupe de psychiatrie
    PSYCHIATRIE_INFANTILE_ET_ADOLESCENTE(SpecialtyGroup.GROUPE_PSYCHIATRIE, "Psychiatrie infantile et adolescente"),
    PSYCHIATRIE_LEGALE(SpecialtyGroup.GROUPE_PSYCHIATRIE, "Psychiatrie légale"),
    PSYCHIATRIE_GENERALE(SpecialtyGroup.GROUPE_PSYCHIATRIE, "Psychiatrie générale"),
    PSYCHIATRIE_DE_LA_VIEILLESSE(SpecialtyGroup.GROUPE_PSYCHIATRIE, "Psychiatrie de la vieillesse"),
    PSYCHIATRIE_DES_TROUBLES_APPRENTISSAGE(SpecialtyGroup.GROUPE_PSYCHIATRIE, "Psychiatrie des troubles d'apprentissage"),
    PSYCHOTHERAPIE(SpecialtyGroup.GROUPE_PSYCHIATRIE, "Psychothérapie"),

    // Groupe de radiologie
    RADIOLOGIE_CLINIQUE(SpecialtyGroup.GROUPE_RADIOLOGIE, "Radiologie clinique"),
    MEDECINE_NUCLEAIRE(SpecialtyGroup.GROUPE_RADIOLOGIE, "Médecine nucléaire"),

    // Groupe chirurgical
    CHIRURGIE_CARDIOTHORACIQUE(SpecialtyGroup.GROUPE_CHIRURGICAL, "Chirurgie cardiothoracique"),
    CHIRURGIE_GENERALE(SpecialtyGroup.GROUPE_CHIRURGICAL, "Chirurgie générale"),
    NEUROCHIRURGIE(SpecialtyGroup.GROUPE_CHIRURGICAL, "Neurochirurgie"),
    OPHTALMOLOGIE(SpecialtyGroup.GROUPE_CHIRURGICAL, "Ophtalmologie"),
    OTOLARYNGOLOGIE(SpecialtyGroup.GROUPE_CHIRURGICAL, "Otolaryngologie"),
    CHIRURGIE_PEDIATRIQUE(SpecialtyGroup.GROUPE_CHIRURGICAL, "Chirurgie pédiatrique"),
    CHIRURGIE_PLASTIQUE(SpecialtyGroup.GROUPE_CHIRURGICAL, "Chirurgie plastique"),
    TRAUMATOLOGIE_ET_CHIRURGIE_ORTHOPEDIQUE(SpecialtyGroup.GROUPE_CHIRURGICAL, "Traumatologie et chirurgie orthopédique"),
    UROLOGIE(SpecialtyGroup.GROUPE_CHIRURGICAL, "Urologie"),
    CHIRURGIE_VASCULAIRE(SpecialtyGroup.GROUPE_CHIRURGICAL, "Chirurgie vasculaire"),

    // Anciennes spécialités (conservées pour compatibilité)
    CARDIOLOGY(SpecialtyGroup.GROUPE_MEDECINE_GENERALE, "Cardiology"),
    IMMUNOLOGY(SpecialtyGroup.GROUPE_PATHOLOGIE, "Immunology"),
    NEUROPATHOLOGY(SpecialtyGroup.GROUPE_PATHOLOGIE, "Neuropathology"),
    DIAGNOSTICS(SpecialtyGroup.GROUPE_PATHOLOGIE, "Diagnostics");

    private final SpecialtyGroup group;
    private final String displayName;

    Specialty(SpecialtyGroup group, String displayName) {
        this.group = group;
        this.displayName = displayName;
    }

    public SpecialtyGroup getGroup() {
        return group;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Specialty fromDisplayName(String name) {
        for (Specialty specialty : Specialty.values()) {
            if (specialty.getDisplayName().equalsIgnoreCase(name)) {
                return specialty;
            }
        }
        throw new IllegalArgumentException("No specialty with display name: " + name);
    }
}

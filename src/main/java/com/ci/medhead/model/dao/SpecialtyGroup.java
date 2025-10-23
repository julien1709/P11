package com.ci.medhead.model.dao;

public enum SpecialtyGroup {
    ANESTHESIE("Anesthésie"),
    ONCOLOGIE_CLINIQUE("Oncologie clinique"),
    GROUPE_DENTAIRE("Groupe dentaire"),
    MEDECINE_URGENCE("Médecine d'urgence"),
    GROUPE_MEDECINE_GENERALE("Groupe de médecine générale"),
    OBSTETRIQUE_ET_GYNECOLOGIE("Obstétrique et gynécologie"),
    GROUPE_PEDIATRIQUE("Groupe pédiatrique"),
    GROUPE_PATHOLOGIE("Groupe de pathologie"),
    GROUPE_PRONOSTICS_ET_SANTE_COMMUNAUTAIRE("Groupe Pronostics et gestion de la santé/Santé communautaire"),
    GROUPE_PSYCHIATRIE("Groupe de psychiatrie"),
    GROUPE_RADIOLOGIE("Groupe de radiologie"),
    GROUPE_CHIRURGICAL("Groupe chirurgical");

    private final String displayName;

    SpecialtyGroup(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

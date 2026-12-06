package com.zelix.klassmaster.license;

public class LicenseDetails extends TemplateTextBase {
    private final String[] licenseFields;

    public LicenseDetails() {
        String[] strings = new String[]{
                "License No.:                                         ",
                "none                                                 ",
                "License Type:                                        ",
                "unlimited                                            ",
                "Licensee:                                            ",
                "Modern Skidder - Google                              ",
                "                                                     ",
                "ModernSkidder@outlook.com",
                "Not used                                             ",
                "Not used                                             "
        };
        this.licenseFields = strings;
    }

    public String getEncodedEvaluationPeriod() {
        return "WHa6SUKKUK";
    }

    public String getEncodedGracePeriod() {
        return "VlW2eUeA0";
    }

    public String getLicenseField(Object integer, Object context) {
        return this.licenseFields[(Integer) integer].trim();
    }

    public String getLicenseToken() {
        return "58#\\u0001\\u00031*\\u0001<\\u000erm";
    }

    public String getEncodedExpiryTime() {
        return "9312562167140";
    }

    public String getRawLicenseField(int index) {
        return this.licenseFields[index];
    }
}

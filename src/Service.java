public class Service{

    /**
     * PDF'teki Tabloya  göre servis profillerini döndürür.
     * @param serviceType Servis adı (örn: "paint")
     * @return İlgili SkillProfile nesnesi,
     * veya servis geçersizse null.
     */
    public static SkillProfile getServiceProfile(String serviceType) {
        switch (serviceType) {
            case "paint":
                return new SkillProfile(70, 60, 50, 85, 90);
            case "web_dev":
                return new SkillProfile(95, 75, 85, 80, 90);
            case "graphic_design":
                return new SkillProfile(75, 85, 95, 70, 85);
            case "data_entry":
                return new SkillProfile(50, 50, 30, 95, 95);
            case "tutoring":
                return new SkillProfile(80, 95, 70, 90, 75);
            case "cleaning":
                return new SkillProfile(40, 60, 40, 90, 85);
            case "writing":
                return new SkillProfile(70, 85, 90, 80, 95);
            case "photography":
                return new SkillProfile(85, 80, 90, 75, 90);
            case "plumbing":
                return new SkillProfile(85, 65, 60, 90, 85);
            case "electrical":
                return new SkillProfile(90, 65, 70, 95, 95);
            default:
                return null; // Geçersiz servis
        }
    }

    /**
     * Bir servisin geçerli olup olmadığını kontrol eder.
     * @param serviceType Kontrol edilecek servis adı
     * @return Geçerliyse true, değilse false
     */
    public static boolean isValidService(String serviceType) {
        // getServiceProfile'da null kontrolü yapmak daha temiz
        // olsa da, mevcut implementasyona uyalım:
        return serviceType.equals("paint") || serviceType.equals("web_dev") ||
                serviceType.equals("graphic_design") || serviceType.equals("data_entry") ||
                serviceType.equals("tutoring") || serviceType.equals("cleaning") ||
                serviceType.equals("writing") || serviceType.equals("photography") ||
                serviceType.equals("plumbing") || serviceType.equals("electrical");
    }

    /**
     * YENİ METOT: Main.java'nın 10 adet heap'i
     * başlatabilmesi için tüm servis isimlerini döndürür.
     * @return 10 servis ismini içeren String dizisi.
     */
    public static String[] getAllServiceNames() {
        return new String[] {
                "paint", "web_dev", "graphic_design", "data_entry", "tutoring",
                "cleaning", "writing", "photography", "plumbing", "electrical"
        };
    }
}
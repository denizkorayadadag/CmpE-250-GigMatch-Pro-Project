import java.util.ArrayList;



public class Customer extends User {
    String customerID;
    int totalSpent;
    int cancelledJobsCount;
    int loyaltyPoints;
    String loyaltyTier;
    ArrayList<String> blacklistedFreelancers;
    ArrayList<String> activeFreelancerIDs; // YENİ
    int totalEmploymentCount;

    public Customer(String customerID) {
        this.customerID = customerID;
        this.totalSpent = 0;
        this.loyaltyPoints = 0; // 0'dan başlar
        this.loyaltyTier = "BRONZE"; // Başlangıç seviyesi
        this.blacklistedFreelancers = new ArrayList<>();
        this.activeFreelancerIDs = new ArrayList<>(); // YENİ
        this.totalEmploymentCount = 0;
    }

    @Override
    public String getID() {
        return customerID;
    }

    /**
     * Mevcut seviyeye göre indirim oranını döndürür.
     * (Değişiklik yok)
     * @return 0.15 (PLATINUM), 0.10 (GOLD), 0.05 (SILVER), 0.0 (BRONZE)
     */
    public double getLoyaltyDiscountRate() {
        return switch (loyaltyTier) {
            case "PLATINUM" -> 0.15;
            case "GOLD" -> 0.10;
            case "SILVER" -> 0.05;
            default -> 0.0;
        };
    }

    /**
     * Mevcut seviyeye göre bir iş için ne kadar ödeme yapılacağını hesaplar.
     * (Değişiklik yok)
     * @param freelancerPrice Freelancer'ın istediği normal ücret
     * @return Müşterinin ödeyeceği indirimli (veya indirimsiz) ücret
     */
    public int calculatePayment(int freelancerPrice) {
        double discountRate = getLoyaltyDiscountRate();
        double payment = freelancerPrice * (1.0 - discountRate);
        return (int) Math.floor(payment); // PDF'e göre [floor]
    }

    /**
     * Müşterinin seviyesini GÜNCELLENMİŞ 'loyaltyPoints' alanına göre belirler.
     * Bu metot, puan kazanıldığında veya kaybedildiğinde çağrılır.
     */


    /**
     * YENİ METOT: Başarılı bir iş tamamlama sonrası çağrılır.
     * 'totalSpent' (sorgu için) ve 'loyaltyPoints' (seviye için) artırılır.
     * Seviye güncellenir.
     * @param paymentAmount Müşterinin ödediği (indirimli) tutar.
     */
    public void applyPayment(int paymentAmount) {
        this.totalSpent += paymentAmount;
    }


    public boolean isBlacklisted(String freelancerID) {
        return blacklistedFreelancers.contains(freelancerID);
    }
}
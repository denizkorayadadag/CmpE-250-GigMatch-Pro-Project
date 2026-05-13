public class Freelancer extends User {
    public SkillProfile skillProfile;
    public String freelancerID;
    public String service;
    public int price;
    public double rating;
    public int completed;
    public int cancelled;
    public boolean available;
    public boolean burnout;
    public String currentCustomerID; // Who they're currently working for
    public String currentJobServiceType; // O ANKİ İŞİN TÜRÜ (change_service hatası için)
    public int monthlyCompletions; // For burnout tracking
    public int monthlyCancellations; // For platform blacklist
    private int totalRatings; // completed + cancelled

    // YENİ ALANLAR (Heap Takibi için)
    public int heapIndex = -1;
    public int compositeScore = 0;

    // *** YENİ ALANLAR (change_service kuyruğu için) ***
    public boolean hasPendingChange = false;
    public String pendingServiceType = null;
    public int pendingServicePrice = 0;


    public Freelancer(String freelancerID, String service, int price, int T, int C, int R, int E, int A) {
        this.freelancerID = freelancerID;
        this.service = service;
        this.price = price;
        this.skillProfile = new SkillProfile(T, C, R, E, A);

        // *** ÖNEMLİ DÜZELTME (Type-2 için) ***
        this.rating = 5.0;  // PDF Kuralı: 1 adet 5 yıldızla başlar
        this.totalRatings = 1; // PDF Kuralı: Toplam 1 puanlaması var

        this.completed = 0;
        this.cancelled = 0;
        this.available = true;
        this.burnout = false;
        this.currentCustomerID = null;
        this.currentJobServiceType = null; // Başlangıçta null
        this.monthlyCompletions = 0;
        this.monthlyCancellations = 0;

        // Kuyruk alanları varsayılan olarak (false, null, 0) başlar
    }

    @Override
    public String getID() {
        return freelancerID;
    }

    // ... (Diğer tüm metodlar aynı kalır: updateRating, calculateCompositeScore, vb.) ...

    public void updateRating(int newRating) {
        int n = this.totalRatings;
        rating = (rating * n + newRating) / (n + 1.0);
        this.totalRatings++;
    }

    public void calculateCompositeScore(SkillProfile serviceProfile) {
        // 1. SKILL SCORE hesapla
        double dotProduct = (this.skillProfile.technicalProficiency * serviceProfile.technicalProficiency) +
                (this.skillProfile.communication * serviceProfile.communication) +
                (this.skillProfile.creativity * serviceProfile.creativity) +
                (this.skillProfile.efficiency * serviceProfile.efficiency) +
                (this.skillProfile.attention * serviceProfile.attention);

        double sumServiceWeights = serviceProfile.technicalProficiency +
                serviceProfile.communication +
                serviceProfile.creativity +
                serviceProfile.efficiency +
                serviceProfile.attention;

        // sumServiceWeights 0 olamaz (PDF'e göre) ama güvenlik
        if (sumServiceWeights == 0) sumServiceWeights = 1;

        double skillScore = dotProduct / (100.0 * sumServiceWeights);

        // 2. RATING SCORE hesapla
        double ratingScore = this.rating / 5.0;

        // 3. RELIABILITY SCORE hesapla
        double reliabilityScore;
        int totalJobs = this.completed + this.cancelled;

        if (totalJobs == 0) {
            reliabilityScore = 1.0;
        } else {
            reliabilityScore = 1.0 - ((double) this.cancelled / totalJobs);
        }

        // 4. BURNOUT PENALTY
        double burnoutPenalty = this.burnout ? 0.45 : 0.0;

        // 5. FINAL COMPOSITE SCORE
        double rawScore = (0.55 * skillScore) +
                (0.25 * ratingScore) +
                (0.20 * reliabilityScore) -
                burnoutPenalty;

        this.compositeScore = (int) Math.floor(10000.0 * rawScore);

        if (this.compositeScore < 0) {
            this.compositeScore = 0;
        }
    }

    public void applySkillGains(String serviceType) {
        SkillProfile serviceProfile = Service.getServiceProfile(serviceType);
        if (serviceProfile == null) return;

        int[] serviceValues = {
                serviceProfile.technicalProficiency,
                serviceProfile.communication,
                serviceProfile.creativity,
                serviceProfile.efficiency,
                serviceProfile.attention
        };
        String[] skillNames = {"T", "C", "R", "E", "A"};
        int[] indices = {0, 1, 2, 3, 4};
        for (int i = 0; i < 5; i++) {
            for (int j = i + 1; j < 5; j++) {
                if (serviceValues[indices[j]] > serviceValues[indices[i]] ||
                        (serviceValues[indices[j]] == serviceValues[indices[i]] && compareSkillNames(skillNames[indices[j]], skillNames[indices[i]]) < 0)) {
                    int temp = indices[i];
                    indices[i] = indices[j];
                    indices[j] = temp;
                }
            }
        }

        int primary = indices[0];
        int secondary1 = indices[1];
        int secondary2 = indices[2];

        int[] currentSkills = {
                this.skillProfile.technicalProficiency,
                this.skillProfile.communication,
                this.skillProfile.creativity,
                this.skillProfile.efficiency,
                this.skillProfile.attention
        };

        currentSkills[primary] = Math.min(100, currentSkills[primary] + 2);
        currentSkills[secondary1] = Math.min(100, currentSkills[secondary1] + 1);
        currentSkills[secondary2] = Math.min(100, currentSkills[secondary2] + 1);

        this.skillProfile.technicalProficiency = currentSkills[0];
        this.skillProfile.communication = currentSkills[1];
        this.skillProfile.creativity = currentSkills[2];
        this.skillProfile.efficiency = currentSkills[3];
        this.skillProfile.attention = currentSkills[4];
    }
    private int compareSkillNames(String s1, String s2) {
        String order = "TCREA";
        return order.indexOf(s1) - order.indexOf(s2);
    }
    public void applySkillDegradation() {
        skillProfile.technicalProficiency = Math.max(0, skillProfile.technicalProficiency - 3);
        skillProfile.communication = Math.max(0, skillProfile.communication - 3);
        skillProfile.creativity = Math.max(0, skillProfile.creativity - 3);
        skillProfile.efficiency = Math.max(0, skillProfile.efficiency - 3);
        skillProfile.attention = Math.max(0, skillProfile.attention - 3);
    }
}
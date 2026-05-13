import java.io.*;
import java.util.Locale;
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Main entry point for GigMatch Pro platform.
 */

public class Main {
    // HashTable'ları ve platform kara listesini statik olarak tut
    static HashTable customers = new HashTable(100003);
    static HashTable freelancers = new HashTable(100003);
    static HashTable platformBannedFreelancers = new HashTable(100003); // Platform banlılar için (optimize)
    // MaxHeap'ler: Her servis tipi için bir heap
    static MaxHeap paintHeap = new MaxHeap();
    static MaxHeap webDevHeap = new MaxHeap();
    static MaxHeap graphicDesignHeap = new MaxHeap();
    static MaxHeap dataEntryHeap = new MaxHeap();
    static MaxHeap tutoringHeap = new MaxHeap();
    static MaxHeap cleaningHeap = new MaxHeap();
    static MaxHeap writingHeap = new MaxHeap();
    static MaxHeap photographyHeap = new MaxHeap();
    static MaxHeap plumbingHeap = new MaxHeap();
    static MaxHeap electricalHeap = new MaxHeap();

    /**
     * Helper method to get the appropriate heap for a service type
     */
    private static MaxHeap getHeapForService(String serviceType) {
        switch (serviceType) {
            case "paint": return paintHeap;
            case "web_dev": return webDevHeap;
            case "graphic_design": return graphicDesignHeap;
            case "data_entry": return dataEntryHeap;
            case "tutoring": return tutoringHeap;
            case "cleaning": return cleaningHeap;
            case "writing": return writingHeap;
            case "photography": return photographyHeap;
            case "plumbing": return plumbingHeap;
            case "electrical": return electricalHeap;
            default: return null;
        }
    }

    public static String registerCustomer(String customerID){
        // ID çakışması kontrolü (Freelancer'da da olmamalı)
        if (customers.containsKey(customerID) || freelancers.containsKey(customerID)) {
            return "Some error occurred in register_customer.";
        }
        Customer customer = new Customer(customerID);
        customers.put(customer);
        return "registered customer " + customerID;
    }
    public static String registerFreelancer(String freelancerID, String serviceType, int price,
                                            int T, int C, int R, int E, int A) {
        // ID çakışması kontrolü (Customer'da da olmamalı)
        if (freelancers.containsKey(freelancerID) || customers.containsKey(freelancerID)) {
            return "Some error occurred in register_freelancer.";
        }
        if (!Service.isValidService(serviceType)) {
            return "Some error occurred in register_freelancer.";
        }
        if (price <= 0 || T < 0 || T > 100 || C < 0 || C > 100 ||
                R < 0 || R > 100 || E < 0 || E > 100 || A < 0 || A > 100) {
            return "Some error occurred in register_freelancer.";
        }

        // DİKKAT: Freelancer constructor'ı 5.0 rating ve 1 totalRating ile başlar (YENİ)
        Freelancer freelancer = new Freelancer(freelancerID, serviceType, price, T, C, R, E, A);
        freelancers.put(freelancer);

        // Composite score hesapla ve heap'e ekle
        SkillProfile serviceProfile = Service.getServiceProfile(serviceType);
        freelancer.calculateCompositeScore(serviceProfile);
        MaxHeap heap = getHeapForService(serviceType);
        if (heap != null) {
            heap.insert(freelancer);
        }

        return "registered freelancer " + freelancerID;
    }


    public static String employFreelancer(String customerID, String freelancerID) {
        User customerUser = customers.get(customerID);
        User freelancerUser = freelancers.get(freelancerID);

        if (customerUser == null || freelancerUser == null) {
            return "Some error occurred in employ.";
        }

        Customer customer = (Customer) customerUser;
        Freelancer freelancer = (Freelancer) freelancerUser;

        if (!freelancer.available) {
            return "Some error occurred in employ.";
        }

        if (platformBannedFreelancers.containsKey(freelancerID)) {
            return "Some error occurred in employ.";
        }

        if (customer.isBlacklisted(freelancerID)) {
            return "Some error occurred in employ.";
        }

        customer.activeFreelancerIDs.add(freelancerID);
        customer.totalEmploymentCount++;

        freelancer.available = false;
        freelancer.currentCustomerID = customerID;

        // DÜZELTME: İşe başladığı servisi kaydet (change_service hatasını önler)
        freelancer.currentJobServiceType = freelancer.service;

        // Heap'ten çıkar (artık müsait değil)
        MaxHeap heap = getHeapForService(freelancer.service);
        if (heap != null) {
            heap.remove(freelancer);
        }

        return customerID + " employed " + freelancerID + " for " + freelancer.service;
    }

    /**
     * DÜZELTİLMİŞ: 'currentJobServiceType' mantığını kullanır
     */
    public static String completeAndRate(String freelancerID, String ratingStr) {
        try {
            User freelancerUser = freelancers.get(freelancerID);

            if (freelancerUser == null) {
                return "Some error occurred in complete_and_rate.";
            }

            Freelancer freelancer = (Freelancer) freelancerUser;

            if (freelancer.currentCustomerID == null) {
                return "Some error occurred in complete_and_rate.";
            }

            int rating = Integer.parseInt(ratingStr);
            if (rating < 0 || rating > 5) {
                return "Some error occurred in complete_and_rate.";
            }

            String customerID = freelancer.currentCustomerID;
            User customerUser = customers.get(customerID);

            if (customerUser == null) {
                return "Some error occurred in complete_and_rate.";
            }

            Customer customer = (Customer) customerUser;

            // Müşterinin aktif iş listesinden çıkar
            boolean wasRemoved = customer.activeFreelancerIDs.remove(freelancerID);

            if (!wasRemoved) {
                return "Some error occurred in complete_and_rate.";
            }

            // DÜZELTME 1: Biten işin servisini al (freelancer'ın mevcut servisinden farklı olabilir)
            String completedJobService = freelancer.currentJobServiceType;

            // Freelancer'ı güncelle
            freelancer.updateRating(rating);
            freelancer.completed++;
            freelancer.monthlyCompletions++;
            if (rating >= 4) {
                // DÜZELTME 2: Doğru (eski) servise göre yetenek uygula
                freelancer.applySkillGains(completedJobService);
            }

            // Müşteriyi güncelle
            int payment = customer.calculatePayment(freelancer.price);
            customer.applyPayment(payment);

            // Freelancer'ı tekrar müsait yap
            freelancer.available = true;
            freelancer.currentCustomerID = null;
            freelancer.currentJobServiceType = null; // DÜZELTME 3: Alanı temizle

            // Composite score'u yeniden hesapla (mevcut/yeni servisine göre)
            SkillProfile serviceProfile = Service.getServiceProfile(freelancer.service);
            freelancer.calculateCompositeScore(serviceProfile);

            // Heap'e geri ekle (mevcut/yeni servisine göre)
            MaxHeap heap = getHeapForService(freelancer.service);
            if (heap != null) {
                heap.insert(freelancer);
            }

            return freelancerID + " completed job for " + customerID + " with rating " + rating;

        } catch (Exception e) {
            return "Some error occurred in complete_and_rate.";
        }
    }

    /**
     * DÜZELTİLMİŞ: 'currentJobServiceType' temizliği ve mantık hatası düzeltildi
     */
    public static String cancelByCustomer(String customerID, String freelancerID) {
        User customerUser = customers.get(customerID);
        User freelancerUser = freelancers.get(freelancerID);

        if (customerUser == null || freelancerUser == null) {
            return "Some error occurred in cancel_by_customer.";
        }

        Customer customer = (Customer) customerUser;
        Freelancer freelancer = (Freelancer) freelancerUser;

        // DÜZELTME: Mantığı netleştir.
        // 1. Freelancer bu müşteri için mi çalışıyor?
        if (freelancer.currentCustomerID == null || !freelancer.currentCustomerID.equals(customerID)) {
            return "Some error occurred in cancel_by_customer.";
        }

        // 2. Müşterinin listesinden çıkarmayı dene
        boolean wasRemoved = customer.activeFreelancerIDs.remove(freelancerID);

        // 3. Eğer listede değilse, bir tutarsızlık var demektir.
        if (!wasRemoved) {
            return "Some error occurred in cancel_by_customer.";
        }
        customer.cancelledJobsCount++;
        freelancer.available = true;
        freelancer.currentCustomerID = null;
        freelancer.currentJobServiceType = null; // DÜZELTME: Alanı temizle

        // Heap'e geri ekle (composite score değişmedi)
        MaxHeap heap = getHeapForService(freelancer.service);
        if (heap != null) {
            heap.insert(freelancer);
        }

        return "cancelled by customer: " + customerID + " cancelled " +  freelancerID;
    }

    /**
     * DÜZELTİLMİŞ: 'currentJobServiceType' temizliği eklendi
     */
    public static String cancelByFreelancer(String freelancerID) {
        User freelancerUser = freelancers.get(freelancerID);

        if (freelancerUser == null) {
            return "Some error occurred in cancel_by_freelancer.";
        }

        Freelancer freelancer = (Freelancer) freelancerUser;

        if (freelancer.currentCustomerID == null) {
            return "Some error occurred in cancel_by_freelancer.";
        }

        String customerID = freelancer.currentCustomerID;
        User customerUser = customers.get(customerID);

        if (customerUser == null) {
            return "Some error occurred in cancel_by_freelancer.";
        }

        Customer customer = (Customer) customerUser;

        // Müşterinin listesinden çıkar
        customer.activeFreelancerIDs.remove(freelancerID);

        // Freelancer ceza alır
        freelancer.updateRating(0); // 0 yıldız ver
        freelancer.cancelled++;
        freelancer.monthlyCancellations++;
        freelancer.applySkillDegradation(); // Yetenek düşür

        // Freelancer müsait olur
        freelancer.available = true;
        freelancer.currentCustomerID = null;
        freelancer.currentJobServiceType = null; // DÜZELTME: Alanı temizle

        // Composite score'u yeniden hesapla ve heap'e geri ekle (skill degradation oldu)
        SkillProfile serviceProfile = Service.getServiceProfile(freelancer.service);
        freelancer.calculateCompositeScore(serviceProfile);
        MaxHeap heap = getHeapForService(freelancer.service);
        if (heap != null) {
            heap.insert(freelancer);
        }

        String result = "cancelled by freelancer: " + freelancerID + " cancelled " + customerID;

        // Platform kara listesi kontrolü
        if (freelancer.monthlyCancellations >= 5 && !platformBannedFreelancers.containsKey(freelancerID)) {
            platformBannedFreelancers.put(freelancer);
            // Platform banlanan freelancer'ı heap'ten de kalıcı olarak çıkar
            if(heap != null) {
                heap.remove(freelancer);
            }
            result += "\nplatform banned freelancer: " + freelancerID;
        }

        return result;
    }

    public static String blacklist(String customerID, String freelancerID) {
        User customerUser = customers.get(customerID);
        User freelancerUser = freelancers.get(freelancerID);

        if (customerUser == null || freelancerUser == null) {
            return "Some error occurred in blacklist.";
        }

        Customer customer = (Customer) customerUser;

        if (customer.isBlacklisted(freelancerID)) {
            return "Some error occurred in blacklist.";
        }

        customer.blacklistedFreelancers.add(freelancerID);
        return customerID + " blacklisted " + freelancerID;
    }

    public static String unblacklist(String customerID, String freelancerID) {
        User customerUser = customers.get(customerID);
        User freelancerUser = freelancers.get(freelancerID);

        if (customerUser == null || freelancerUser == null) {
            return "Some error occurred in unblacklist.";
        }
        Customer customer = (Customer) customerUser;
        if (!customer.isBlacklisted(freelancerID)) {
            return "Some error occurred in unblacklist.";
        }
        customer.blacklistedFreelancers.remove(freelancerID);
        return customerID + " unblacklisted " + freelancerID;
    }

    public static String queryFreelancer(String freelancerID) {
        String isAvailable;
        String isBurnout;
        User freelancerUser = freelancers.get(freelancerID);

        if (freelancerUser == null) {
            return "Some error occurred in query_freelancer.";
        }

        Freelancer freelancer = (Freelancer) freelancerUser;

        if (platformBannedFreelancers.containsKey(freelancerID)) {
            isAvailable = "no";
        } else {
            isAvailable = freelancer.available ? "yes" : "no";
        }

        isBurnout = freelancer.burnout ? "yes" : "no";

        double ratingRounded = (double)Math.round(freelancer.rating * 10) / 10.0;

        return freelancer.freelancerID + ": " + freelancer.service + ", price: " + freelancer.price +
                ", rating: " + ratingRounded +
                ", completed: " + freelancer.completed + ", cancelled: " + freelancer.cancelled +
                ", skills: (" + freelancer.skillProfile.technicalProficiency + "," +
                freelancer.skillProfile.communication + "," +
                freelancer.skillProfile.creativity + "," +
                freelancer.skillProfile.efficiency + "," +
                freelancer.skillProfile.attention + "), available: " + isAvailable +
                ", burnout: " + isBurnout;
    }

    public static String queryCustomer(String customerID) {
        User customerUser = customers.get(customerID);

        if (customerUser == null) {
            return "Some error occurred in query_customer.";
        }

        Customer customer = (Customer) customerUser;

        return customer.customerID + ": total spent: $" + customer.totalSpent +
                ", loyalty tier: " + customer.loyaltyTier +
                ", blacklisted freelancer count: " + customer.blacklistedFreelancers.size() +
                ", total employment count: " + customer.totalEmploymentCount;
    }

    // --- TYPE 2 METHODS ---

    public static String requestJob(String customerID, String serviceType, String numCandidatesStr) {
        try {
            User customerUser = customers.get(customerID);
            if (customerUser == null) {
                return "Some error occurred in request_job.";
            }
            if (!Service.isValidService(serviceType)) {
                return "Some error occurred in request_job.";
            }
            int numCandidates = Integer.parseInt(numCandidatesStr);
            Customer customer = (Customer) customerUser;
            MaxHeap heap = getHeapForService(serviceType);
            if (heap == null) {
                return "Some error occurred in request_job.";
            }

            ArrayList<Freelancer> candidates = new ArrayList<>();
            ArrayList<Freelancer> allExtracted = new ArrayList<>();

            // Heap'ten sırayla çıkar ve filtrele
            while (!heap.isEmpty()) {
                Freelancer f = heap.extractMax();
                if (f == null) break;
                allExtracted.add(f); // Geri eklemek için sakla
                if (platformBannedFreelancers.containsKey(f.freelancerID)) {
                    continue;
                }
                if (customer.isBlacklisted(f.freelancerID)) {
                    continue;
                }
                candidates.add(f);
                if (candidates.size() >= numCandidates) {
                    break;
                }
            }
            // Çıkarılan ama seçilmeyenleri heap'e geri yükle
            Freelancer best = null;
            if (!candidates.isEmpty()) {
                best = candidates.get(0);
            }
            for (Freelancer f : allExtracted) {
                if (f != best) {
                    heap.insert(f);
                }
            }
            if (candidates.isEmpty()) {
                return "no freelancers available";
            }
            StringBuilder result = new StringBuilder();
            result.append("available freelancers for ").append(serviceType)
                    .append(" (top ").append(Math.min(numCandidates, candidates.size())).append("):");

            for (int i=0; i < candidates.size() && i < numCandidates; i++) {
                Freelancer f = candidates.get(i);
                double ratingRounded = (double)Math.round(f.rating * 10) / 10.0;
                result.append("\n").append(f.freelancerID)
                        .append(" - composite: ").append(f.compositeScore)
                        .append(", price: ").append(f.price)
                        .append(", rating: ").append(ratingRounded);
            }

            // En iyi freelancer'ı (best) otomatik olarak employ et
            result.append("\nauto-employed best freelancer: ")
                    .append(best.freelancerID).append(" for customer ").append(customerID);

            // Employment işlemini gerçekleştir (best zaten heap'ten çıkarılmış durumda)
            customer.activeFreelancerIDs.add(best.freelancerID);
            customer.totalEmploymentCount++;
            best.available = false;
            best.currentCustomerID = customerID;
            best.currentJobServiceType = best.service; // DÜZELTME

            return result.toString();

        } catch (Exception e) {
            return "Some error occurred in request_job.";
        }
    }

    /**
     * DÜZELTİLMİŞ: Değişikliği hemen UYGULAMAZ, kuyruğa alır.
     */
    public static String changeService(String freelancerID, String newServiceType, String newPriceStr) {
        try {
            User freelancerUser = freelancers.get(freelancerID);

            if (freelancerUser == null) {
                return "Some error occurred in change_service.";
            }

            if (!Service.isValidService(newServiceType)) {
                return "Some error occurred in change_service.";
            }

            int newPrice = Integer.parseInt(newPriceStr);
            if (newPrice <= 0) {
                return "Some error occurred in change_service.";
            }

            Freelancer freelancer = (Freelancer) freelancerUser;
            String oldService = freelancer.service;

            // *** DÜZELTME: Değişikliği hemen UYGULAMA. Kuyruğa al. ***

            // Değişikliği 'pending' (beklemede) olarak işaretle
            freelancer.hasPendingChange = true;
            freelancer.pendingServiceType = newServiceType;
            freelancer.pendingServicePrice = newPrice;

            // PDF'in istediği 'queued' çıktısını ver
            return "service change for " + freelancerID + " queued from " + oldService + " to " + newServiceType;

        } catch (Exception e) {
            return "Some error occurred in change_service.";
        }
    }

    /**
     * DÜZELTİLMİŞ: 3 BÖLÜM: 1. Service Change, 2. Burnout, 3. Loyalty
     */
    public static String simulateMonth() {

        // --- BÖLÜM 1: HİZMET DEĞİŞİKLİKLERİNİ UYGULA (YENİ BÖLÜM) ---
        for (int i = 0; i < freelancers.capacity; i++) {
            LinkedList<User> chain = freelancers.buckets.get(i);

            for (User user : chain) {
                if (user instanceof Freelancer) {
                    Freelancer f = (Freelancer) user;

                    if (f.hasPendingChange) {
                        String oldService = f.service;
                        String newService = f.pendingServiceType;

                        // Eğer freelancer müsaitse (heap'teyse), eski heap'ten çıkar
                        if (f.available) {
                            MaxHeap oldHeap = getHeapForService(oldService);
                            if (oldHeap != null && oldHeap != getHeapForService(newService)) {
                                oldHeap.remove(f);
                            }
                        }

                        // Değişiklikleri uygula
                        f.service = newService;
                        f.price = f.pendingServicePrice;

                        // Yeni servise göre skoru yeniden hesapla
                        SkillProfile serviceProfile = Service.getServiceProfile(f.service);
                        f.calculateCompositeScore(serviceProfile);

                        // Eğer freelancer hala müsaitse, yeni heap'e ekle (veya güncelle)
                        if (f.available) {
                            MaxHeap newHeap = getHeapForService(f.service);
                            if (newHeap != null) {
                                // Eğer aynı heap'teyse 'update' yeterli
                                if (getHeapForService(oldService) == newHeap) {
                                    newHeap.update(f);
                                } else { // Farklı heap'e geçtiyse 'insert'
                                    newHeap.insert(f);
                                }
                            }
                        }

                        // Kuyruğu temizle
                        f.hasPendingChange = false;
                        f.pendingServiceType = null;
                        f.pendingServicePrice = 0;
                    }
                }
            }
        }

        // --- BÖLÜM 2: FREELANCER BURNOUT VE HEAP GÜNCELLEME ---
        for (int i = 0; i < freelancers.capacity; i++) {
            LinkedList<User> chain = freelancers.buckets.get(i);
            for (User user : chain) {
                if (user instanceof Freelancer) {
                    Freelancer f = (Freelancer) user;

                    // Not: Servisi yeni değişmiş olabilir, ama burnout
                    // durumu aylık tamamlamaya göre belirlenir.
                    boolean oldBurnout = f.burnout;

                    if (!f.burnout && f.monthlyCompletions >= 5) {
                        f.burnout = true;
                    }
                    if (f.burnout && f.monthlyCompletions <= 2) {
                        f.burnout = false;
                    }

                    f.monthlyCompletions = 0;
                    f.monthlyCancellations = 0;

                    if (f.burnout != oldBurnout) {
                        SkillProfile serviceProfile = Service.getServiceProfile(f.service);
                        f.calculateCompositeScore(serviceProfile);
                        if (f.available) {
                            MaxHeap heap = getHeapForService(f.service);
                            if (heap != null) {
                                heap.update(f);
                            }
                        }
                    }
                }
            }
        }

        // --- BÖLÜM 3: CUSTOMER LOYALTY TIER GÜNCELLEME ---
        for (int i = 0; i < customers.capacity; i++) {
            LinkedList<User> chain = customers.buckets.get(i);
            for (User user : chain) {
                if (user instanceof Customer) {
                    Customer c = (Customer) user;
                    c.loyaltyPoints = Math.max(0,c.totalSpent - c.cancelledJobsCount*250);
                    if (c.loyaltyPoints >= 5000) {
                        c.loyaltyTier = "PLATINUM";
                    } else if (c.loyaltyPoints >= 2000) {
                        c.loyaltyTier = "GOLD";
                    } else if (c.loyaltyPoints >= 500) {
                        c.loyaltyTier = "SILVER";
                    } else {
                        c.loyaltyTier = "BRONZE";
                    }
                }
            }
        }

        return "month complete";
    }

    public static String updateSkill(String freelancerID, String TStr, String CStr,
                                     String RStr, String EStr, String AStr) {
        try {
            User freelancerUser = freelancers.get(freelancerID);

            if (freelancerUser == null) {
                return "Some error occurred in update_skill.";
            }

            int T = Integer.parseInt(TStr);
            int C = Integer.parseInt(CStr);
            int R = Integer.parseInt(RStr);
            int E = Integer.parseInt(EStr);
            int A = Integer.parseInt(AStr);

            if (T < 0 || T > 100 || C < 0 || C > 100 ||
                    R < 0 || R > 100 || E < 0 || E > 100 || A < 0 || A > 100) { // Hata düzeltildi
                return "Some error occurred in update_skill.";
            }

            Freelancer freelancer = (Freelancer) freelancerUser;

            // Skill'leri güncelle
            freelancer.skillProfile.technicalProficiency = T;
            freelancer.skillProfile.communication = C;
            freelancer.skillProfile.creativity = R;
            freelancer.skillProfile.efficiency = E;
            freelancer.skillProfile.attention = A;

            // Composite score'u yeniden hesapla
            SkillProfile serviceProfile = Service.getServiceProfile(freelancer.service);
            freelancer.calculateCompositeScore(serviceProfile);

            // Eğer available ise heap'te pozisyonunu güncelle
            if (freelancer.available) {
                MaxHeap heap = getHeapForService(freelancer.service);
                if (heap != null) {
                    heap.update(freelancer);
                }
            }

            return "updated skills of " + freelancerID + " for " + freelancer.service;

        } catch (Exception e) {
            return "Some error occurred in update_skill.";
        }
    }

    // --- Ana Okuma/Yazma Metodları ---

    public static void main(String[] args) {
        Locale.setDefault(Locale.US); // Ondalıklı sayılarda nokta kullanımı için
        if (args.length != 2) {
            System.err.println("Usage: java Main <input_file> <output_file>");
            System.exit(1);
        }

        String inputFile = args[0];
        String outputFile = args[1];

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {

            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                processCommand(line, writer);
            }

        } catch (IOException e) {
            System.err.println("Error reading/writing files: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Komutları işleyen metod
     */
    private static void processCommand(String command, BufferedWriter writer)
            throws IOException {

        String[] parts = command.split("\\s+");
        String operation = parts[0];
        String result = ""; // Sonucu tutacak

        try {
            switch (operation) {
                case "register_customer":
                    result = registerCustomer(parts[1]);
                    break;

                case "register_freelancer":
                    int price = Integer.parseInt(parts[3]);
                    int T = Integer.parseInt(parts[4]);
                    int C = Integer.parseInt(parts[5]);
                    int R = Integer.parseInt(parts[6]);
                    int E = Integer.parseInt(parts[7]);
                    int A = Integer.parseInt(parts[8]);

                    result = registerFreelancer(parts[1], parts[2], price, T, C, R, E, A);
                    break;

                case "employ": // PDF'teki 'employ' komutu
                case "employ_freelancer": // Tablodaki 'employ_freelancer' komutu
                    result = employFreelancer(parts[1], parts[2]);
                    break;

                case "complete_and_rate":
                    result = completeAndRate(parts[1], parts[2]);
                    break;

                case "cancel_by_customer":
                    result = cancelByCustomer(parts[1], parts[2]);
                    break;

                case "cancel_by_freelancer":
                    result = cancelByFreelancer(parts[1]);
                    break;

                case "blacklist":
                    result = blacklist(parts[1], parts[2]);
                    break;

                case "unblacklist":
                    result = unblacklist(parts[1], parts[2]);
                    break;

                case "query_freelancer":
                    result = queryFreelancer(parts[1]);
                    break;

                case "query_customer":
                    result = queryCustomer(parts[1]);
                    break;

                // --- Type 2 and Type 3 Commands ---
                case "request_job":
                    result = requestJob(parts[1], parts[2], parts[3]);
                    break;

                case "change_service":
                    result = changeService(parts[1], parts[2], parts[3]);
                    break;

                case "simulate_month":
                    result = simulateMonth();
                    break;

                case "update_skill":
                    result = updateSkill(parts[1], parts[2], parts[3], parts[4], parts[5], parts[6]);
                    break;

                default:
                    result = "Unknown command: " + operation;
            }
            writer.write(result);
            writer.newLine();
        } catch (Exception e) {
            writer.write("Error processing command: " + command);
            writer.newLine();
        }

    }
}
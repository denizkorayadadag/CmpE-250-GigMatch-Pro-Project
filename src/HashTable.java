import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Bu HashTable, SADECE 'User' (veya User'dan türeyen Customer, Freelancer)
 * nesnelerini saklamak için tasarlanmıştır.
 * 'Entry' sınıfı KULLANMAZ.
 * Anahtarı (key), nesnenin kendi içindeki 'getID()' metodundan okur.
 */
public class HashTable {
    public ArrayList<LinkedList<User>> buckets;
    public int capacity;

    /**
     * Constructor
     * @param initialCapacity Kova sayısı (örn: 100003)
     */
    public HashTable(int initialCapacity) {
        this.capacity = initialCapacity;
        this.buckets = new ArrayList<>(capacity);
        for (int i = 0; i < capacity; i++) {
            buckets.add(new LinkedList<>());
        }
    }

    /**
     * Hash fonksiyonu. Girdi olarak String ID alır.
     */
    private int hash(String key) {
        return Math.abs(key.hashCode()) % capacity;
    }

    /**
     * Anahtarın (ID) tabloda olup olmadığını kontrol eder.
     * Bu, register* metodları için zorunludur.
     */
    public boolean containsKey(String key) {
        int index = hash(key);
        LinkedList<User> chain = buckets.get(index);

        // Zincirdeki her User objesinin içine bak
        for (User u : chain) {
            // Anahtarı objenin kendi 'getID()' metoduyla karşılaştır
            if (u.getID().equals(key)) {
                return true;
            }
        }
        // Anahtar bulunamadı
        return false;
    }
    public void put(User value) {
        // Anahtarı (ID) doğrudan objenin kendisinden al
        String key = value.getID();
        int index = hash(key);
        LinkedList<User> chain = buckets.get(index);
        chain.add(value);
    }
    public User get(String key) {
        int index = hash(key);
        LinkedList<User> chain = buckets.get(index);
        for (User u : chain) {
            if (u.getID().equals(key)) {
                return u;
            }
        }
        return null;
    }

}
package com.labpro.util;

// Asumsi kelas Sort dan Order sudah ada dan berfungsi
// import com.labpro.model.enums.Direction; // Mungkin diperlukan jika Sort menggunakan Direction

public class Pageable {

    private int page; // Nomor halaman (biasanya 0-indexed atau 1-indexed)
    private int size; // Jumlah item per halaman
    private Sort sort; // Informasi sorting

    /**
     * Konstruktor default.
     * Inisialisasi dengan nilai default, misal halaman pertama, ukuran tertentu.
     */
    public Pageable() {
        this.page = 0; // Default halaman pertama (0-indexed)
        this.size = 10; // Default ukuran halaman
        this.sort = null; // Tidak ada sorting default
    }

    /**
     * Konstruktor dengan parameter halaman dan ukuran.
     * @param page Nomor halaman yang diminta.
     * @param size Ukuran halaman yang diminta.
     */
    public Pageable(int page, int size) {
        this.page = Math.max(0, page); // Pastikan halaman tidak negatif
        this.size = Math.max(1, size); // Pastikan ukuran halaman minimal 1
        this.sort = null;
    }

    /**
     * Konstruktor dengan parameter halaman, ukuran, dan sorting.
     * @param page Nomor halaman.
     * @param size Ukuran halaman.
     * @param sort Objek Sort untuk sorting.
     */
    public Pageable(int page, int size, Sort sort) {
        this(page, size); // Panggil constructor lain
        this.sort = sort;
    }

    /**
     * Mendapatkan nomor halaman saat ini.
     * @return Nomor halaman.
     */
    public int getPage() { // Return type harusnya int
        return this.page;
    }

    /**
     * Mendapatkan ukuran halaman.
     * @return Ukuran halaman.
     */
    public int getSize() { // Return type harusnya int
        return this.size;
    }

    /**
     * Mendapatkan informasi sorting.
     * @return Objek Sort.
     */
    public Sort getSort() { // Return type harusnya Sort
        return this.sort;
    }

    /**
     * Membuat objek Pageable untuk halaman berikutnya.
     * @return Pageable baru untuk halaman selanjutnya.
     */
    public Pageable next() { // Return type harusnya Pageable
        return new Pageable(this.page + 1, this.size, this.sort);
    }

    /**
     * Membuat objek Pageable untuk halaman sebelumnya.
     * @return Pageable baru untuk halaman sebelumnya, atau halaman pertama jika saat ini di halaman pertama.
     */
    public Pageable previous() { // Return type harusnya Pageable
        if (this.page == 0) {
            return this; // Sudah di halaman pertama
        }
        return new Pageable(this.page - 1, this.size, this.sort);
    }

    /**
     * Membuat objek Pageable untuk halaman pertama.
     * @return Pageable baru untuk halaman pertama.
     */
    public Pageable first() {
        return new Pageable(0, this.size, this.sort);
    }

    /**
     * Mengecek apakah ada halaman sebelumnya.
     * @return true jika ada halaman sebelumnya, false jika tidak.
     */
    public boolean hasPrevious() {
        return this.page > 0;
    }

    // Setter jika diperlukan (misalnya, untuk membangun Pageable secara bertahap)
    public void setPage(int page) {
        this.page = Math.max(0, page);
    }

    public void setSize(int size) {
        this.size = Math.max(1, size);
    }

    public void setSort(Sort sort) {
        this.sort = sort;
    }
}
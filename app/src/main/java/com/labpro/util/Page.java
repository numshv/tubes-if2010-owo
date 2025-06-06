package com.labpro.util;

import java.util.Collections;
import java.util.List;

public class Page<T> {

    private List<T> content; // Konten untuk halaman saat ini
    private int pageNumber; // Nomor halaman saat ini (0-indexed)
    private int pageSize; // Ukuran halaman yang diminta
    private long totalElements; // Jumlah total elemen di semua halaman
    private int totalPages; // Jumlah total halaman

    /**
     * Konstruktor default, membuat halaman kosong.
     */
    public Page() {
        this.content = Collections.emptyList(); // Konten default adalah list kosong
        this.pageNumber = 0;
        this.pageSize = 0;
        this.totalElements = 0L;
        this.totalPages = 0;
    }

    /**
     * Konstruktor untuk membuat objek Page.
     * @param content Daftar item untuk halaman saat ini.
     * @param pageNumber Nomor halaman saat ini (0-indexed).
     * @param pageSize Ukuran halaman yang diminta.
     * @param totalElements Jumlah total elemen di semua halaman.
     */
    public Page(List<T> content, int pageNumber, int pageSize, long totalElements) {
        if (content == null) {
            this.content = Collections.emptyList();
        } else {
            this.content = content;
        }
        this.pageNumber = pageNumber;
        this.pageSize = (pageSize == 0 && totalElements > 0 && !this.content.isEmpty()) ? this.content.size() : pageSize; // Handle jika pageSize 0 tapi ada konten
        this.totalElements = totalElements;
        
        if (this.pageSize > 0) {
            this.totalPages = (int) Math.ceil((double) this.totalElements / this.pageSize);
        } else if (this.totalElements > 0 && !this.content.isEmpty()) { // Jika pageSize 0 tapi ada elemen, anggap 1 halaman
             this.totalPages = 1;
        }
         else {
            this.totalPages = 0;
        }
    }
    
    /**
     * Konstruktor alternatif yang juga menerima totalPages yang sudah dihitung.
     */
    public Page(List<T> content, int pageNumber, int pageSize, long totalElements, int totalPages) {
        if (content == null) {
            this.content = Collections.emptyList();
        } else {
            this.content = content;
        }
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
    }


    /**
     * Mendapatkan konten untuk halaman saat ini.
     * @return List item.
     */
    public List<T> getContent() {
        return this.content; //
    }

    /**
     * Mendapatkan nomor halaman saat ini (0-indexed).
     * @return Nomor halaman.
     */
    public int getPageNumber() {
        return this.pageNumber; //
    }

    /**
     * Mendapatkan ukuran halaman yang dikonfigurasi.
     * @return Ukuran halaman.
     */
    public int getPageSize() {
        return this.pageSize; //
    }

    /**
     * Mendapatkan jumlah total elemen di semua halaman.
     * @return Jumlah total elemen.
     */
    public long getTotalElements() {
        return this.totalElements; //
    }

    /**
     * Mendapatkan jumlah total halaman.
     * @return Jumlah total halaman.
     */
    public int getTotalPages() {
        return this.totalPages; //
    }

    /**
     * Mengecek apakah ada halaman berikutnya.
     * @return true jika ada halaman berikutnya, false jika tidak.
     */
    public boolean hasNext() {
        return this.pageNumber + 1 < this.totalPages; //
    }

    /**
     * Mengecek apakah ada halaman sebelumnya.
     * @return true jika ada halaman sebelumnya, false jika tidak.
     */
    public boolean hasPrevious() {
        return this.pageNumber > 0; //
    }

    /**
     * Mengecek apakah ini adalah halaman pertama.
     * @return true jika ini halaman pertama.
     */
    public boolean isFirst() {
        return this.pageNumber == 0;
    }

    /**
     * Mengecek apakah ini adalah halaman terakhir.
     * @return true jika ini halaman terakhir.
     */
    public boolean isLast() {
        return !hasNext();
    }

    /**
     * Mengecek apakah halaman ini memiliki konten.
     * @return true jika ada konten, false jika tidak.
     */
    public boolean hasContent() {
        return this.content != null && !this.content.isEmpty();
    }
}
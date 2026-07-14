package uangharian;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import repository.KategoriRepository;
import repository.PengeluaranRepository;
import repository.ProfileRepository;
import uangharian.model.Pengeluaran;
import uangharian.model.UserProfile;


@Controller
public class AppController {

    @Autowired private ProfileRepository profileRepo;
    @Autowired private PengeluaranRepository pengeluaranRepo;
    @Autowired private KategoriRepository kategoriRepo;
   
    
    @GetMapping("/")
    public String home(@RequestParam(required = false) String bulan,
                       Model model,
                       HttpSession session) {

    	UserProfile profile = (UserProfile) session.getAttribute("user");

    	if (profile == null) {
    	    return "redirect:/login";
    	}

    	System.out.println("User login = " + profile.getId());
    	System.out.println("Bulan = " + bulan);

    
    	boolean bulanDipilihUser = (bulan != null && !bulan.isEmpty());

    	if (!bulanDipilihUser) {
    	    bulan = java.time.LocalDate.now().toString().substring(0, 7);
    	}

    	List<Pengeluaran> daftar =
    	        pengeluaranRepo.findByUserAndTanggalStartingWith(profile, bulan);
    	System.out.println("Jumlah data = " + daftar.size());

    	model.addAttribute("bulanDipilih", bulan);

    	if (!bulanDipilihUser) {
            String hariIni = java.time.LocalDate.now().toString();

            boolean sudahInputHariIni = daftar.stream()
                    .anyMatch(p -> hariIni.equals(p.getTanggal()));

            if (!sudahInputHariIni
                    && !model.containsAttribute("pesanSukses")
                    && !model.containsAttribute("kategoriBerhasil")
                    && !model.containsAttribute("pesanTambah")
                    && !model.containsAttribute("pesanEdit")
                    && !model.containsAttribute("pesanHapus")
                    && !model.containsAttribute("pesanBudget")) {

                model.addAttribute("ingatHariIni",
                        "Hari ini kamu belum mencatat pengeluaran. Jangan lupa dicatat ya 😊");
            }
    	}

        int totalPengeluaran = daftar.stream().mapToInt(Pengeluaran::getNominal).sum();
        double totalBudget = profile.getTotalBudget();

        long hariTerlewati = 0;
        long sisaHari = profile.getTargetHari();

        if (profile.getTanggalMulai() != null && !profile.getTanggalMulai().isEmpty()) {
            try {
                java.time.LocalDate mulai = java.time.LocalDate.parse(profile.getTanggalMulai());
                java.time.LocalDate hariIniDate = java.time.LocalDate.now();

                hariTerlewati = java.time.temporal.ChronoUnit.DAYS.between(mulai, hariIniDate);
                if (hariTerlewati < 0) {
                    hariTerlewati = 0;
                }
                sisaHari = Math.max(0, profile.getTargetHari() - hariTerlewati);
            } catch (Exception e) {
              
            }
        }

        model.addAttribute("hariTerlewati", hariTerlewati);
        model.addAttribute("sisaHari", sisaHari);

        //  STATUS WARNA KARTU + PESAN PERINGATAN BUDGET CERDAS
        //
        //  Logika:
        //  1. Hitung budget harian ideal = totalBudget / targetHari
        //  2. Hitung budget ideal yang seharusnya sudah terpakai sampai hari ini
        //     = budgetHarian * hariTerlewati
        //  3. Bandingkan sisa budget dengan sisa hari yang masih harus dilalui
        //  4. Tentukan status: aman / hampirHabis / tidakCukup / habis

        String statusSaldo    = "aman";
        String statusPesan    = "";
        String statusSubPesan = "";

        int sisaBudget = profile.getTotalBudget() - totalPengeluaran;

        if (totalBudget > 0 && profile.getTargetHari() > 0) {

            double persentase     = ((double) totalPengeluaran / totalBudget) * 100;
            double budgetHarian   = totalBudget / (double) profile.getTargetHari();
            double kebutuhanSisaHari = budgetHarian * sisaHari;

            String sisaBudgetFmt = String.format("%,d", sisaBudget).replace(',', '.');

            if (sisaBudget <= 0) {
                // Budget sudah benar-benar habis / minus
                statusSaldo    = "bahaya";
                statusPesan    = "Budget Anda Telah Habis";
                statusSubPesan = sisaHari > 0
                    ? "Budget sudah habis, namun masih ada " + sisaHari + " hari tersisa dalam target Anda. Kurangi pengeluaran segera!"
                    : "Budget sudah habis dan target hari telah selesai.";

            } else if (sisaHari > 0 && sisaBudget < kebutuhanSisaHari * 0.5) {
                // Sisa budget kurang dari 50% dari yang seharusnya tersedia → tidak akan cukup
                statusSaldo    = "bahaya";
                statusPesan    = "Budget Tidak Akan Cukup!";
                statusSubPesan = "Sisa budget Rp " + sisaBudgetFmt
                    + " tidak cukup untuk " + sisaHari + " hari ke depan."
                    + " Seharusnya masih tersedia sekitar Rp "
                    + String.format("%,d", (int) kebutuhanSisaHari).replace(',', '.')
                    + ". Hemat lebih ketat!";
                model.addAttribute("warnPersen80", statusPesan);

            } else if (persentase >= 80 || (sisaHari > 0 && sisaBudget < kebutuhanSisaHari)) {
                // Pengeluaran >= 80% ATAU sisa budget di bawah kebutuhan ideal
                statusSaldo    = "waspada";
                statusPesan    = "Perhatian! Budget Hampir Habis";
                statusSubPesan = "Sisa budget Anda tinggal Rp " + sisaBudgetFmt + "."
                    + (sisaHari > 0
                        ? " Gunakan lebih hemat agar cukup untuk " + sisaHari + " hari ke depan."
                        : " Gunakan dengan bijak.");
                model.addAttribute("warnPersen70", statusPesan);

            } else {
                // Kondisi aman
                statusSaldo    = "aman";
                statusPesan    = "Budget Aman";
                statusSubPesan = "Sisa budget Anda masih mencukupi"
                    + (sisaHari > 0
                        ? " untuk " + sisaHari + " hari ke depan."
                        : ".");
            }

        } else if (totalBudget > 0) {
            // Budget ada tapi target hari belum diset, pakai logika persen biasa
            double persentase = ((double) totalPengeluaran / totalBudget) * 100;
            if (persentase >= 80) {
                statusSaldo    = "bahaya";
                statusPesan    = "Perhatian! Budget Hampir Habis";
                statusSubPesan = "Pengeluaran sudah mencapai "
                    + String.format("%.0f", persentase) + "% dari total budget.";
                model.addAttribute("warnPersen80", statusPesan);
            } else if (persentase >= 70) {
                statusSaldo    = "waspada";
                statusPesan    = "Budget Sudah Dipakai 70%";
                statusSubPesan = "Sisa budget Anda tinggal "
                    + String.format("%.0f", 100 - persentase) + "%. Mulai hemat!";
                model.addAttribute("warnPersen70", statusPesan);
            } else {
                statusSaldo    = "aman";
                statusPesan    = "Budget Aman";
                statusSubPesan = "Pengeluaran masih dalam batas wajar.";
            }
        }

        model.addAttribute("statusSaldo", statusSaldo);
        model.addAttribute("statusPesan", statusPesan);
        model.addAttribute("statusSubPesan", statusSubPesan);

        model.addAttribute("daftarKategori",
                kategoriRepo.findByUser(profile));        
        model.addAttribute("pengeluaran", new Pengeluaran());
        model.addAttribute("profile", profile);
        model.addAttribute("daftarPengeluaran", daftar);
        model.addAttribute("totalPengeluaran", totalPengeluaran);
        
        model.addAttribute("budgetFormat",
                String.format("%,d", profile.getTotalBudget()).replace(',', '.'));

        model.addAttribute("pengeluaranFormat",
                String.format("%,d", totalPengeluaran).replace(',', '.'));

        model.addAttribute("sisaSaldoFormat",
                String.format("%,d", profile.getTotalBudget() - totalPengeluaran)
                        .replace(',', '.'));

        return "keuangan";
    }

    @PostMapping("/setup/simpan")
    public String saveProfile(@ModelAttribute("userProfile") UserProfile profile,
                              RedirectAttributes ra) {

        if (profileRepo.findByUsername(profile.getUsername()) != null) {

            ra.addFlashAttribute("error",
                    "Username sudah digunakan, silakan pilih username lain.");

            return "redirect:/register";
        }
        profileRepo.save(profile);

        ra.addFlashAttribute("usernameBaru", profile.getUsername());
        ra.addFlashAttribute("passwordBaru", profile.getPassword());

        return "redirect:/login";
    }
    
    @PostMapping("/keuangan/simpan")
    public String simpanPengeluaran(@ModelAttribute Pengeluaran pengeluaran,
                                     HttpSession session,
                                     RedirectAttributes ra) {

        UserProfile profile = (UserProfile) session.getAttribute("user");

        if (profile == null) {
            return "redirect:/login";
        }

        if (pengeluaran.getKategori() == null
                || pengeluaran.getKategori().getId() == null) {

            ra.addFlashAttribute("error",
                    "Kategori wajib dipilih sebelum menambah pengeluaran. "
                  + "Silakan tambah kategori terlebih dahulu.");
            return "redirect:/";
        }

        pengeluaran.setUser(profile);  
        pengeluaran.setIdPengeluaran("P" + System.currentTimeMillis());

        pengeluaranRepo.save(pengeluaran);

        ra.addFlashAttribute("pesanTambah",
                "Pengeluaran berhasil ditambahkan.");
        return "redirect:/";
    }
    
    @GetMapping("/keuangan/edit/{id}")
    public String editPengeluaran(@PathVariable String id,
                                  Model model,
                                  HttpSession session) {

        Pengeluaran pengeluaran = pengeluaranRepo.findById(id).orElse(null);

        if (pengeluaran == null) {
            return "redirect:/";
        }

        UserProfile profile = (UserProfile) session.getAttribute("user");

        if (profile == null) {
            return "redirect:/login";
        }

        model.addAttribute("profile", profile);
        model.addAttribute("pengeluaran", pengeluaran);
        model.addAttribute("daftarKategori",
                kategoriRepo.findByUser(profile));

        return "edit_pengeluaran";
    }
    
    @PostMapping("/keuangan/update")
    public String updatePengeluaran(@ModelAttribute Pengeluaran pengeluaran,
                                    HttpSession session,
                                    RedirectAttributes ra) {

        UserProfile user = (UserProfile) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        pengeluaran.setUser(user);

        pengeluaranRepo.save(pengeluaran);

        ra.addFlashAttribute("pesanEdit",
                "Pengeluaran berhasil diperbarui.");
        return "redirect:/";
    }
    
    @PostMapping("/budget/update")
    public String updateBudget(@RequestParam int totalBudget,
                               HttpSession session,
                               RedirectAttributes ra) {

        UserProfile user = (UserProfile) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        user.setTotalBudget(totalBudget);
        profileRepo.save(user);

        session.setAttribute("user", user);

        ra.addFlashAttribute("pesanBudget",
                "Budget berhasil diperbarui.");

        return "redirect:/";
    }
    
    @GetMapping("/keuangan/hapus/{id}")
    public String hapusPengeluaran(@PathVariable String id,
                                   HttpSession session,
                                   RedirectAttributes ra) {

        UserProfile user = (UserProfile) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        Pengeluaran pengeluaran = pengeluaranRepo.findById(id).orElse(null);

        if (pengeluaran == null) {
            ra.addFlashAttribute("error", "Data tidak ditemukan.");
            return "redirect:/";
        }

        if (pengeluaran.getUser().getId() != user.getId()) {
            return "redirect:/";
        }

        pengeluaranRepo.delete(pengeluaran);

        ra.addFlashAttribute("pesanHapus",
                "Pengeluaran berhasil dihapus.");

        return "redirect:/";
    }
}
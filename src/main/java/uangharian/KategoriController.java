package uangharian;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import repository.KategoriRepository;
import uangharian.model.Kategori;
import uangharian.model.UserProfile;

@Controller
public class KategoriController {

    @Autowired
    private KategoriRepository kategoriRepo;

    @PostMapping("/kategori/tambah")
    public String tambahKategori(
            @RequestParam String namaKategori,
            HttpSession session,
            RedirectAttributes ra) {

        UserProfile user = (UserProfile) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        Kategori kategori = new Kategori();
        kategori.setNamaKategori(namaKategori);
        kategori.setUser(user);

        kategoriRepo.save(kategori);

        ra.addFlashAttribute("kategoriBerhasil",
                "Kategori berhasil ditambahkan!");

        return "redirect:/";
    }
}
package com.contoh.rakbaca.config;

import com.contoh.rakbaca.entity.Buku;
import com.contoh.rakbaca.entity.Kategori;
import com.contoh.rakbaca.entity.KoleksiBuku;
import com.contoh.rakbaca.entity.Pengguna;
import com.contoh.rakbaca.entity.Rak;
import com.contoh.rakbaca.repository.BukuRepository;
import com.contoh.rakbaca.repository.KoleksiBukuRepository;
import com.contoh.rakbaca.repository.PenggunaRepository;
import com.contoh.rakbaca.security.PasswordHasher;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final PenggunaRepository penggunaRepository;
    private final BukuRepository bukuRepository;
    private final KoleksiBukuRepository koleksiBukuRepository;

    public DataSeeder(PenggunaRepository penggunaRepository, BukuRepository bukuRepository,
            KoleksiBukuRepository koleksiBukuRepository) {
        this.penggunaRepository = penggunaRepository;
        this.bukuRepository = bukuRepository;
        this.koleksiBukuRepository = koleksiBukuRepository;
    }

    @Override
    public void run(String... args) {
        boolean penggunaBaru = false;
        Pengguna pembaca = penggunaRepository.findByEmailIgnoreCase("pembaca@rakbaca.id").orElse(null);
        if (pembaca == null) {
            pembaca = penggunaRepository.save(new Pengguna("Pembaca Rakbaca", "pembaca@rakbaca.id",
                    PasswordHasher.hash("rakbaca123"), false));
            penggunaBaru = true;
        }

        Buku bumiManusia = seedBuku("Bumi Manusia", "Pramoedya Ananta Toer",
                "9789799731234", 535, "/covers/bumi-manusia.jpg", Kategori.FIKSI);
        Buku laskarPelangi = seedBuku("Laskar Pelangi", "Andrea Hirata",
                "9789793062795", 529, "/covers/laskar-pelangi.jpg", Kategori.FIKSI);
        Buku atomicHabits = seedBuku("Atomic Habits", "James Clear",
                "9780735211292", 320, "/covers/atomic-habits.jpg", Kategori.NON_FIKSI);
        Buku sapiens = seedBuku("Sapiens", "Yuval Noah Harari",
                "9780062316097", 498, "/covers/sapiens.jpg", Kategori.ILMIAH);
        Buku pulang = seedBuku("Pulang", "Leila S. Chudori",
                "9786020311812", 461, "/covers/pulang.jpg", Kategori.FIKSI);
        Buku filosofiTeras = seedBuku("Filosofi Teras", "Henry Manampiring",
                "9786024125323", 344, "/covers/filosofi-teras.jpg", Kategori.NON_FIKSI);

        seedBuku("Bumi", "Tere Liye",
                "9786020822134", 440, "/covers/bumi.jpg", Kategori.FIKSI);
        seedBuku("Bulan", "Tere Liye",
                "9786020314112", 400, "/covers/bulan.jpg", Kategori.FIKSI);
        seedBuku("Matahari", "Tere Liye",
                "9786020332116", 390, "/covers/matahari.jpg", Kategori.FIKSI);
        seedBuku("Bintang", "Tere Liye",
                "9786020351179", 392, "/covers/bintang.jpg", Kategori.FIKSI);
        seedBuku("Ceros dan Batozar", "Tere Liye",
                "9786020385914", 376, "/covers/ceros-dan-batozar.jpg", Kategori.FIKSI);
        seedBuku("Komet", "Tere Liye",
                "9786020385938", 384, "/covers/komet.jpg", Kategori.FIKSI);
        seedBuku("Komet Minor", "Tere Liye",
                "9786020623399", 376, "/covers/komet-minor.jpg", Kategori.FIKSI);
        seedBuku("Selena", "Tere Liye",
                "9786020385945", 368, "/covers/selena.jpg", Kategori.FIKSI);
        seedBuku("Nebula", "Tere Liye",
                "9786020639536", 376, "/covers/nebula.jpg", Kategori.FIKSI);
        seedBuku("Si Putih", "Tere Liye",
                "9786020652252", 376, "/covers/si-putih.jpg", Kategori.FIKSI);
        seedBuku("Lumpu", "Tere Liye",
                "9786020652283", 368, "/covers/lumpu.jpg", Kategori.FIKSI);
        seedBuku("Bibi Gill", "Tere Liye",
                "9786239726249", 358, "/covers/bibi-gill.jpg", Kategori.FIKSI);
        seedBuku("Sagaras", "Tere Liye",
                "9786239726256", 386, "/covers/sagaras.jpg", Kategori.FIKSI);
        seedBuku("Matahari Minor", "Tere Liye",
                "9786239987893", 361, "/covers/matahari-minor.jpg", Kategori.FIKSI);
        seedBuku("ILY", "Tere Liye",
                "9786238829699", 380, "/covers/ily.jpg", Kategori.FIKSI);
        seedBuku("Aldebaran Bagian 1", "Tere Liye",
                "9786347046017", 400, "/covers/aldebaran-bagian-1.jpg", Kategori.FIKSI);
        seedBuku("Hana-Tara-Hata", "Tere Liye",
                "9786347046031", 400, "/covers/hana-tara-hata.jpg", Kategori.FIKSI);

        seedBuku("Dune", "Frank Herbert",
                "9780441172719", 412, "/covers/dune.jpg", Kategori.FIKSI);
        seedBuku("Thinking, Fast and Slow", "Daniel Kahneman",
                "9780374533557", 499, "/covers/thinking-fast-and-slow.jpg", Kategori.ILMIAH);
        seedBuku("The Psychology of Money", "Morgan Housel",
                "9780857197689", 256, "/covers/psychology-of-money.jpg", Kategori.NON_FIKSI);

        seedBuku("Norwegian Wood", "Haruki Murakami",
                "9780375704024", 296, "/covers/norwegian-wood.jpg", Kategori.FIKSI);
        seedBuku("The Old Man and the Sea", "Ernest Hemingway",
                "9780684801223", 127, "/covers/the-old-man-and-the-sea.jpg", Kategori.FIKSI);
        seedBuku("The Hobbit", "J.R.R. Tolkien",
                "9780547928227", 310, "/covers/the-hobbit.jpg", Kategori.FIKSI);
        seedBuku("One Piece, Vol. 1", "Eiichiro Oda",
                "9781421536255", 208, "/covers/one-piece-vol-1.jpg", Kategori.FIKSI);
        seedBuku("Naruto, Vol. 1", "Masashi Kishimoto",
                "9781569319000", 192, "/covers/naruto-vol-1.jpg", Kategori.FIKSI);
        seedBuku("Educated", "Tara Westover",
                "9780399590504", 352, "/covers/educated.jpg", Kategori.NON_FIKSI);
        seedBuku("Deep Work", "Cal Newport",
                "9781455586691", 296, "/covers/deep-work.jpg", Kategori.NON_FIKSI);
        seedBuku("A Brief History of Time", "Stephen Hawking",
                "9780553380163", 212, "/covers/a-brief-history-of-time.jpg", Kategori.ILMIAH);
        seedBuku("The Selfish Gene", "Richard Dawkins",
                "9780198788607", 360, "/covers/the-selfish-gene.jpg", Kategori.ILMIAH);
        seedBuku("Cosmos", "Carl Sagan",
                "9780345539434", 396, "/covers/cosmos.jpg", Kategori.ILMIAH);
        seedBuku("Fundamentals of Business Process Management",
                "Marlon Dumas, Marcello La Rosa, Jan Mendling, Hajo A. Reijers",
                "9783662565087", 426, "/covers/fundamentals-of-business-process-management.jpg", Kategori.ILMIAH);

        seedBuku("Gödel, Escher, Bach: An Eternal Golden Braid", "Douglas R. Hofstadter",
                "9780465026562", 777, "/covers/godel-escher-bach.jpg", Kategori.ILMIAH);
        seedBuku("The Structure of Scientific Revolutions", "Thomas S. Kuhn",
                "9780226458113", 264, "/covers/the-structure-of-scientific-revolutions.jpg", Kategori.ILMIAH);
        seedBuku("Silent Spring", "Rachel Carson",
                "9780618249060", 400, "/covers/silent-spring.jpg", Kategori.ILMIAH);
        seedBuku("The Code Book", "Simon Singh",
                "9780385495325", 411, "/covers/the-code-book.jpg", Kategori.ILMIAH);
        seedBuku("Why We Sleep", "Matthew Walker",
                "9781501144318", 368, "/covers/why-we-sleep.jpg", Kategori.ILMIAH);

        seedBuku("Man's Search for Meaning", "Viktor E. Frankl",
                "9780807014295", 192, "/covers/mans-search-for-meaning.jpg", Kategori.NON_FIKSI);
        seedBuku("The Diary of a Young Girl", "Anne Frank",
                "9780553296983", 283, "/covers/the-diary-of-a-young-girl.jpg", Kategori.NON_FIKSI);
        seedBuku("Born a Crime", "Trevor Noah",
                "9780399588174", 288, "/covers/born-a-crime.jpg", Kategori.NON_FIKSI);
        seedBuku("Becoming", "Michelle Obama",
                "9781524763138", 448, "/covers/becoming.jpg", Kategori.NON_FIKSI);
        seedBuku("Outliers", "Malcolm Gladwell",
                "9780316017930", 336, "/covers/outliers.jpg", Kategori.NON_FIKSI);

        seedTambahan(Kategori.FIKSI, new String[][] {
                {"The Great Gatsby", "F. Scott Fitzgerald", "9780743273565", "180", null},
                {"To Kill a Mockingbird", "Harper Lee", "9780061120084", "336", null},
                {"1984", "George Orwell", "9780451524935", "328", null},
                {"Animal Farm", "George Orwell", "9780452284240", "144", "https://covers.openlibrary.org/b/id/11261770-M.jpg?default=false"},
                {"Pride and Prejudice", "Jane Austen", "9780141439518", "432", null},
                {"The Catcher in the Rye", "J.D. Salinger", "9780316769488", "277", null},
                {"The Lord of the Rings", "J.R.R. Tolkien", "9780618640157", "1178", null},
                {"Harry Potter and the Philosopher's Stone", "J.K. Rowling", "9780747532699", "223", null},
                {"The Alchemist", "Paulo Coelho", "9780062315007", "208", null},
                {"The Kite Runner", "Khaled Hosseini", "9781594631931", "371", null},
                {"A Thousand Splendid Suns", "Khaled Hosseini", "9781594489501", "372", null},
                {"Life of Pi", "Yann Martel", "9780156027328", "326", null},
                {"The Book Thief", "Markus Zusak", "9780375842207", "552", null},
                {"The Fault in Our Stars", "John Green", "9780142424179", "313", null},
                {"The Hunger Games", "Suzanne Collins", "9780439023528", "374", null},
                {"The Maze Runner", "James Dashner", "9780385737951", "375", null},
                {"Divergent", "Veronica Roth", "9780062024039", "487", null},
                {"The Chronicles of Narnia", "C.S. Lewis", "9780064471190", "767", null},
                {"Frankenstein", "Mary Shelley", "9780486282114", "166", null},
                {"Dracula", "Bram Stoker", "9780486411095", "418", null},
                {"The Picture of Dorian Gray", "Oscar Wilde", "9780141439570", "254", null},
                {"Wuthering Heights", "Emily Brontë", "9780141439556", "416", null},
                {"Jane Eyre", "Charlotte Brontë", "9780141441146", "507", null},
                {"The Little Prince", "Antoine de Saint-Exupéry", "9780156012195", "96", null}
        });

        seedTambahan(Kategori.NON_FIKSI, new String[][] {
                {"The 7 Habits of Highly Effective People", "Stephen R. Covey", "9781982137274", "432", null},
                {"How to Win Friends and Influence People", "Dale Carnegie", "9780671027032", "288", null},
                {"The Power of Habit", "Charles Duhigg", "9780812981605", "371", null},
                {"Grit", "Angela Duckworth", "9781501111105", "333", null},
                {"Mindset", "Carol S. Dweck", "9780345472328", "320", null},
                {"Rich Dad Poor Dad", "Robert T. Kiyosaki", "9781612680194", "336", null},
                {"The Lean Startup", "Eric Ries", "9780307887894", "336", null},
                {"Zero to One", "Peter Thiel", "9780804139298", "224", null},
                {"Start with Why", "Simon Sinek", "9781591846444", "256", null},
                {"Leaders Eat Last", "Simon Sinek", "9781591845324", "368", null},
                {"The Subtle Art of Not Giving a F*ck", "Mark Manson", "9780062457714", "224", null},
                {"Everything Is F*cked", "Mark Manson", "9780062888433", "288", null},
                {"The Four Agreements", "Don Miguel Ruiz", "9781878424310", "138", null},
                {"The Almanack of Naval Ravikant", "Eric Jorgenson", "9781544514215", "244", null},
                {"Think and Grow Rich", "Napoleon Hill", "9781585424337", "320", null},
                {"The Millionaire Next Door", "Thomas J. Stanley", "9781589795471", "258", null},
                {"The Total Money Makeover", "Dave Ramsey", "9781595550781", "272", null},
                {"The Intelligent Investor", "Benjamin Graham", "9780060555665", "640", null},
                {"The Warren Buffett Way", "Robert G. Hagstrom", "9781118503256", "320", null},
                {"Common Stocks and Uncommon Profits", "Philip Fisher", "9780471445500", "320", null},
                {"The Snowball", "Alice Schroeder", "9780553384611", "832", null},
                {"Shoe Dog", "Phil Knight", "9781501135910", "400", null},
                {"Steve Jobs", "Walter Isaacson", "9781451648539", "656", null},
                {"Elon Musk", "Ashlee Vance", "9780062301239", "400", null},
                {"The Innovators", "Walter Isaacson", "9781476708690", "544", null},
                {"Thinking in Systems", "Donella H. Meadows", "9781603580557", "240", null},
                {"The Design of Everyday Things", "Don Norman", "9780465050659", "368", null},
                {"Made to Stick", "Chip Heath & Dan Heath", "9780812981537", "320", "https://covers.openlibrary.org/b/id/7004880-M.jpg?default=false"},
                {"Switch", "Chip Heath & Dan Heath", "9780385516225", "320", "https://covers.openlibrary.org/b/id/6968365-M.jpg?default=false"},
                {"Decisive", "Chip Heath & Dan Heath", "9780307956392", "320", null},
                {"Influence", "Robert B. Cialdini", "9780061241895", "320", null},
                {"Pre-Suasion", "Robert B. Cialdini", "9781501109805", "432", "https://covers.openlibrary.org/b/id/7880005-M.jpg?default=false"},
                {"Yes!", "Noah J. Goldstein", "9781439100513", "288", "https://covers.openlibrary.org/b/id/5424007-M.jpg?default=false"},
                {"The Tipping Point", "Malcolm Gladwell", "9780316346627", "320", null},
                {"Blink", "Malcolm Gladwell", "9780316010665", "320", null},
                {"David and Goliath", "Malcolm Gladwell", "9780316204361", "320", null},
                {"Freakonomics", "Steven D. Levitt", "9780060731335", "320", null},
                {"SuperFreakonomics", "Steven D. Levitt", "9780060889579", "288", null},
                {"The Black Swan", "Nassim Nicholas Taleb", "9780812973815", "480", null},
                {"Antifragile", "Nassim Nicholas Taleb", "9780812979688", "544", null}
        });

        seedTambahan(Kategori.ILMIAH, new String[][] {
                {"The Origin of Species", "Charles Darwin", "9780451529060", "576", null},
                {"The Blind Watchmaker", "Richard Dawkins", "9780393351491", "496", null},
                {"The Ancestor's Tale", "Richard Dawkins", "9780618619160", "688", null},
                {"The Extended Phenotype", "Richard Dawkins", "9780192880512", "336", null},
                {"The Greatest Show on Earth", "Richard Dawkins", "9781416594796", "480", null},
                {"The God Delusion", "Richard Dawkins", "9780618680009", "464", null},
                {"The Demon-Haunted World", "Carl Sagan", "9780345409461", "480", null},
                {"Pale Blue Dot", "Carl Sagan", "9780345376596", "384", null},
                {"The Dragons of Eden", "Carl Sagan", "9780345346292", "288", null},
                {"Broca's Brain", "Carl Sagan", "9780345336897", "384", null},
                {"The Universe in a Nutshell", "Stephen Hawking", "9780553802023", "216", null},
                {"The Grand Design", "Stephen Hawking", "9780553384548", "208", "https://covers.openlibrary.org/b/id/6565532-M.jpg?default=false"},
                {"Brief Answers to the Big Questions", "Stephen Hawking", "9781984819192", "256", null},
                {"A Briefer History of Time", "Stephen Hawking", "9780553385465", "176", null},
                {"Physics of the Impossible", "Michio Kaku", "9780307278821", "354", null},
                {"Hyperspace", "Michio Kaku", "9780385477055", "384", null},
                {"Parallel Worlds", "Michio Kaku", "9781400033720", "448", null},
                {"The Future of Humanity", "Michio Kaku", "9780385542760", "352", "https://covers.openlibrary.org/b/id/8807416-M.jpg?default=false"},
                {"The Fabric of the Cosmos", "Brian Greene", "9780375727207", "576", null},
                {"The Elegant Universe", "Brian Greene", "9780375711882", "464", "https://covers.openlibrary.org/b/id/1007630-M.jpg?default=false"},
                {"Einstein: His Life and Universe", "Walter Isaacson", "9780743264730", "675", null},
                {"The Information: A History, a Theory, a Flood", "James Gleick", "9780375423727", "526", null},
                {"Chaos: Making a New Science", "James Gleick", "9780143113454", "384", null},
                {"Genius: The Life and Science of Richard Feynman", "James Gleick", "9780679747048", "544", null},
                {"Surely You're Joking, Mr. Feynman!", "Richard P. Feynman", "9780393316049", "350", null},
                {"What Do You Care What Other People Think?", "Richard P. Feynman", "9780393320923", "256", null},
                {"The Feynman Lectures on Physics", "Richard P. Feynman", "9780465023820", "560", null},
                {"QED: The Strange Theory of Light and Matter", "Richard P. Feynman", "9780691164090", "192", null},
                {"The Character of Physical Law", "Richard P. Feynman", "9780262560030", "192", null},
                {"Six Easy Pieces", "Richard P. Feynman", "9780465025275", "176", null},
                {"A Short History of Nearly Everything", "Bill Bryson", "9780767908184", "544", null},
                {"The Body: A Guide for Occupants", "Bill Bryson", "9780385539302", "464", null},
                {"The Code Breaker", "Walter Isaacson", "9781982115852", "536", null},
                {"The Gene: An Intimate History", "Siddhartha Mukherjee", "9781476733500", "608", null},
                {"The Emperor of All Maladies", "Siddhartha Mukherjee", "9781439170915", "592", null},
                {"The Song of the Cell", "Siddhartha Mukherjee", "9781982117351", "496", null},
                {"The Immortal Life of Henrietta Lacks", "Rebecca Skloot", "9781400052189", "381", null},
                {"The Sixth Extinction", "Elizabeth Kolbert", "9780805092998", "336", null},
                {"Under a White Sky", "Elizabeth Kolbert", "9781984823270", "256", "https://covers.openlibrary.org/b/id/10501777-M.jpg?default=false"}
        });

        if (penggunaBaru) {
            LocalDate hariIni = LocalDate.now();
            LocalDateTime sekarang = LocalDateTime.now();

            koleksiBukuRepository.saveAll(List.of(
                    new KoleksiBuku(pembaca, bumiManusia, Rak.SEDANG_DIBACA, 120, hariIni.minusDays(10),
                            sekarang.minusHours(2), hariIni.minusDays(10), null),
                    new KoleksiBuku(pembaca, atomicHabits, Rak.SEDANG_DIBACA, 48, hariIni.minusDays(6),
                            sekarang.minusDays(1), hariIni.minusDays(6), null),
                    new KoleksiBuku(pembaca, filosofiTeras, Rak.SEDANG_DIBACA, 20, hariIni.minusDays(4),
                            sekarang.minusDays(3), hariIni.minusDays(4), null),
                    new KoleksiBuku(pembaca, laskarPelangi, Rak.BERIKUTNYA, 0, hariIni.minusDays(3), null),
                    new KoleksiBuku(pembaca, sapiens, Rak.BERIKUTNYA, 0, hariIni.minusDays(1), null),
                    new KoleksiBuku(pembaca, pulang, Rak.SELESAI, pulang.getTotalHalaman(), hariIni.minusDays(20),
                            sekarang.minusDays(10), hariIni.minusDays(20), hariIni.minusDays(10))));
        }

        log.info("Data awal siap: pengguna id={}, {} buku di katalog", pembaca.getId(), bukuRepository.count());
        log.info("Akun demo: pembaca@rakbaca.id / rakbaca123");
    }

    private void seedTambahan(Kategori kategori, String[][] daftar) {
        for (String[] data : daftar) {
            String urlSampul = data[4] != null
                    ? data[4]
                    : "https://covers.openlibrary.org/b/isbn/" + data[2] + "-M.jpg?default=false";
            seedBuku(data[0], data[1], data[2], Integer.parseInt(data[3]), urlSampul, kategori);
        }
    }

    private Buku seedBuku(String judul, String penulis, String isbn, int totalHalaman, String urlSampul,
            Kategori kategori) {
        Optional<Buku> tersedia = bukuRepository.findFirstByJudulIgnoreCase(judul);
        if (tersedia.isPresent()) {
            Buku buku = tersedia.get();
            if (urlSampul != null && !urlSampul.equals(buku.getUrlSampul())) {
                buku.setUrlSampul(urlSampul);
                bukuRepository.save(buku);
            }
            return buku;
        }
        return bukuRepository.save(new Buku(judul, penulis, isbn, totalHalaman, urlSampul, kategori));
    }
}

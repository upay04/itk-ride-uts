// ============================================================
// ITK-Ride: Sistem Pemesanan Ojek Kampus
// OOP - Enkapsulasi Kotlin
// ============================================================

class Penumpang(val nama: String, saldoAwal: Double) {

    var saldo: Double = saldoAwal
        private set

    fun topUp(jumlah: Double) {
        if (jumlah <= 0) {
            println("[ERROR] Top up gagal: Jumlah harus lebih dari 0.")
        } else {
            saldo += jumlah
            println("[INFO] Top up berhasil. Saldo $nama sekarang: Rp$saldo")
        }
    }

    fun bayar(jumlah: Double): Boolean {
        return if (saldo < jumlah) {
            println("[ERROR] Pembayaran gagal: Saldo $nama tidak mencukupi. Saldo: Rp$saldo, Butuh: Rp$jumlah")
            false
        } else {
            saldo -= jumlah
            println("[INFO] Pembayaran Rp$jumlah berhasil. Sisa saldo $nama: Rp$saldo")
            true
        }
    }
}

class Driver(val nama: String, statusAwal: String = "Online") {

    var statusDriver: String = statusAwal
        private set

    fun ubahStatus(statusBaru: String) {
        val statusValid = listOf("Online", "Offline", "Sibuk")
        if (statusBaru !in statusValid) {
            println("[ERROR] Status '$statusBaru' tidak valid. Pilih: Online/Offline/Sibuk")
        } else {
            statusDriver = statusBaru
            println("[INFO] Status driver $nama diubah menjadi: $statusDriver")
        }
    }

    fun tersedia(): Boolean = statusDriver == "Online"
}

class Perjalanan(
    private val penumpang: Penumpang,
    private val driver: Driver,
    private val estimasiHarga: Double
) {
    var statusPerjalanan: String = "Menunggu"
        private set

    fun prosesOrder(): Boolean {
        println("\n--- Memproses Order ---")
        println("Penumpang : ${penumpang.nama}")
        println("Driver    : ${driver.nama} (${driver.statusDriver})")
        println("Est. Harga: Rp$estimasiHarga")

        if (!driver.tersedia()) {
            println("[TOLAK] Order ditolak: Driver ${driver.nama} sedang '${driver.statusDriver}'.")
            statusPerjalanan = "Ditolak"
            return false
        }

        if (penumpang.saldo < estimasiHarga) {
            println("[TOLAK] Order ditolak: Saldo ${penumpang.nama} tidak mencukupi.")
            statusPerjalanan = "Ditolak"
            return false
        }

        val berhasil = penumpang.bayar(estimasiHarga)
        return if (berhasil) {
            driver.ubahStatus("Sibuk")
            statusPerjalanan = "Berlangsung"
            println("[SUKSES] Perjalanan dimulai! Status: $statusPerjalanan")
            true
        } else {
            statusPerjalanan = "Ditolak"
            false
        }
    }
}

fun main() {
    println("========================================")
    println("      SIMULASI SISTEM ITK-RIDE          ")
    println("========================================")

    val penumpang1 = Penumpang("Andi", 10000.0)
    val penumpang2 = Penumpang("Budi", 50000.0)
    val driver1 = Driver("Pak Joko", "Online")
    val driver2 = Driver("Pak Banu", "Sibuk")

    // SIMULASI GAGAL #1: Saldo tidak cukup
    println("\n[TEST 1] Penumpang saldo kurang:")
    val order1 = Perjalanan(penumpang1, driver1, 25000.0)
    order1.prosesOrder()

    // SIMULASI GAGAL #2: Driver sedang Sibuk
    println("\n[TEST 2] Driver tidak tersedia:")
    val order2 = Perjalanan(penumpang2, driver2, 15000.0)
    order2.prosesOrder()

    // SIMULASI GAGAL #3: Akses langsung saldo (tidak bisa!)
    println("\n[TEST 3] Mencoba ubah saldo langsung → DIKOMPILER BLOKIR (private set)")

    // SIMULASI SUKSES
    println("\n[TEST 4] Transaksi sah:")
    val order3 = Perjalanan(penumpang2, driver1, 20000.0)
    order3.prosesOrder()

    println("\n========== REKAP AKHIR ==========")
    println("Saldo ${penumpang1.nama}: Rp${penumpang1.saldo}")
    println("Saldo ${penumpang2.nama}: Rp${penumpang2.saldo}")
    println("Status ${driver1.nama}: ${driver1.statusDriver}")
}
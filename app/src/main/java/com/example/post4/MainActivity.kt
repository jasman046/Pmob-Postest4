package com.example.post4 // Pastikan ini adalah nama package kamu

import android.os.Bundle
import android.view.Gravity
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import com.example.post4.databinding.ActivityMainBinding


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var dbWarga: DatabaseWarga
    private lateinit var wargaDao: WargaDao
    private lateinit var appExecutors: AppExecutor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inisialisasi dari praktikum
        appExecutors = AppExecutor()
        dbWarga = DatabaseWarga.getDatabase(applicationContext)
        wargaDao = dbWarga.wargaDao()

        setupSpinner()
        observeDatabase()

        binding.btnSimpanData.setOnClickListener {
            simpanDataWarga()
        }

        binding.btnResetData.setOnClickListener {
            resetDatabase()
        }
    }

    // Fungsi untuk setup Spinner Status Pernikahan
    private fun setupSpinner() {
        ArrayAdapter.createFromResource(
            this,
            R.array.status_pernikahan_array,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerStatus.adapter = adapter
        }
    }

    // Fungsi untuk mengamati database dan update UI
    private fun observeDatabase() {
        val wargaList: LiveData<List<Warga>> = wargaDao.getAllWarga()
        wargaList.observe(this, Observer { list ->
            if (list.isEmpty()) {
                binding.tvDaftarWarga.text = "Belum ada data warga yang tersimpan."
            } else {
                val stringBuilder = StringBuilder()
                list.forEachIndexed { index, warga ->
                    stringBuilder.append("${index + 1}. ${warga.nama} (${warga.jenisKelamin}) - ${warga.statusPernikahan}\n")
                    stringBuilder.append("   NIK: ${warga.nik}\n")
                    stringBuilder.append("   Alamat: RT ${warga.rt}/RW ${warga.rw}, ${warga.desa}, ${warga.kecamatan}, ${warga.kabupaten}\n\n")
                }
                binding.tvDaftarWarga.text = stringBuilder.toString()
            }
        })
    }

    // Fungsi untuk tombol Simpan Data
    private fun simpanDataWarga() {
        val nama = binding.etNamaLengkap.text.toString().trim()
        val nik = binding.etNIK.text.toString().trim()
        val kabupaten = binding.etKabupaten.text.toString().trim()
        val kecamatan = binding.etKecamatan.text.toString().trim()
        val desa = binding.etDesa.text.toString().trim()
        val rt = binding.etRT.text.toString().trim()
        val rw = binding.etRW.text.toString().trim()

        val selectedGenderId = binding.radioGroupGender.checkedRadioButtonId
        val gender = findViewById<RadioButton>(selectedGenderId).text.toString()

        val status = binding.spinnerStatus.selectedItem.toString()

        // Validasi
        if (nama.isEmpty() || nik.isEmpty() || kabupaten.isEmpty() || kecamatan.isEmpty() || desa.isEmpty() || rt.isEmpty() || rw.isEmpty()) {
            showCustomToast("Semua data harus diisi!", android.R.drawable.ic_dialog_alert)
            return
        }

        // Buat objek Warga
        val warga = Warga(
            nama = nama,
            nik = nik,
            kabupaten = kabupaten,
            kecamatan = kecamatan,
            desa = desa,
            rt = rt,
            rw = rw,
            jenisKelamin = gender,
            statusPernikahan = status
        )

        // Simpan ke DB menggunakan AppExecutor
        appExecutors.diskIO.execute {
            wargaDao.insert(warga)
            runOnUiThread {
                showCustomToast("Data berhasil disimpan!", android.R.drawable.ic_dialog_info)
                clearForm()
            }
        }
    }

    // Fungsi untuk tombol Reset Data
    private fun resetDatabase() {
        appExecutors.diskIO.execute {
            wargaDao.deleteAll()
            runOnUiThread {
                showCustomToast("Semua data berhasil dihapus!", android.R.drawable.ic_dialog_info)
                clearForm()
            }
        }
    }

    // Helper untuk membersihkan form
    private fun clearForm() {
        binding.etNamaLengkap.setText("")
        binding.etNIK.setText("")
        binding.etKabupaten.setText("")
        binding.etKecamatan.setText("")
        binding.etDesa.setText("")
        binding.etRT.setText("")
        binding.etRW.setText("")
        binding.radioGroupGender.check(R.id.rbLakiLaki)
        binding.spinnerStatus.setSelection(0)
        binding.etNamaLengkap.requestFocus()
    }

    // Helper untuk menampilkan Toast kustom sesuai gambar
    private fun showCustomToast(message: String, iconResId: Int) {
        val inflater = layoutInflater
        val layout = inflater.inflate(R.layout.layout_custom_toast, findViewById(R.id.custom_toast_container))

        val tvMessage = layout.findViewById<TextView>(R.id.tvToastMessage)
        val ivIcon = layout.findViewById<ImageView>(R.id.ivToastIcon)

        tvMessage.text = message
        ivIcon.setImageResource(iconResId)

        Toast(applicationContext).apply {
            duration = Toast.LENGTH_LONG
            view = layout
            setGravity(Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL, 0, 100)
            show()
        }
    }
}
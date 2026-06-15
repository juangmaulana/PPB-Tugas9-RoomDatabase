package com.example.register.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.register.data.Siswa
import com.example.register.data.SiswaDao
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class StudentViewModel(private val dao: SiswaDao) : ViewModel() {

    enum class SearchFilter { ALL, NAME, EMAIL, PHONE }

    data class ErrorForm(val namaError: String? = null, val emailError: String? = null, val nomorHpError: String? = null)

    sealed class PesanUi {
        data class TampilPesan(val pesan: String) : PesanUi()
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchFilter = MutableStateFlow(SearchFilter.ALL)
    val searchFilter: StateFlow<SearchFilter> = _searchFilter.asStateFlow()

    val siswaList: StateFlow<List<Siswa>> = combine(_searchQuery, _searchFilter) { q, f -> q to f }
        .flatMapLatest { (query, filter) ->
            if (query.isBlank()) dao.getAllSiswa()
            else when (filter) {
                SearchFilter.ALL   -> dao.cariSiswa(query)
                SearchFilter.NAME  -> dao.cariSiswaByNama(query)
                SearchFilter.EMAIL -> dao.cariSiswaByEmail(query)
                SearchFilter.PHONE -> dao.cariSiswaByNomorHp(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _errorForm = MutableStateFlow(ErrorForm())
    val errorForm: StateFlow<ErrorForm> = _errorForm.asStateFlow()

    private val _pesanUi = MutableSharedFlow<PesanUi>()
    val pesanUi: SharedFlow<PesanUi> = _pesanUi.asSharedFlow()

    fun tambahSiswa(nama: String, email: String, nomorHp: String) {
        var namaError: String? = null
        var emailError: String? = null
        if (nama.isBlank()) namaError = "Nama wajib diisi"
        if (!email.matches(Regex("[^@]+@[^@]+\\.[^@]+"))) emailError = "Format email tidak valid"
        if (namaError != null || emailError != null) {
            _errorForm.value = ErrorForm(namaError, emailError)
            return
        }
        viewModelScope.launch {
            val adaEmail = dao.getSiswaByEmail(email)
            if (adaEmail != null) {
                _errorForm.value = ErrorForm(null, "Email sudah terdaftar")
                return@launch
            }
            if (nomorHp.isNotBlank()) {
                val adaHp = dao.getSiswaByNomorHp(nomorHp)
                if (adaHp != null) {
                    _errorForm.value = ErrorForm(null, null, "Nomor HP sudah terdaftar")
                    return@launch
                }
            }
            dao.insertSiswa(Siswa(nama = nama, email = email, nomorHp = nomorHp, tanggalDibuat = System.currentTimeMillis()))
            _pesanUi.emit(PesanUi.TampilPesan("Siswa berhasil ditambahkan"))
            _errorForm.value = ErrorForm()
        }
    }

    fun hapusSiswa(siswa: Siswa) {
        viewModelScope.launch {
            dao.deleteSiswa(siswa)
            _pesanUi.emit(PesanUi.TampilPesan("Siswa dihapus"))
        }
    }

    fun editSiswa(siswa: Siswa) {
        var namaError: String? = null
        var emailError: String? = null
        if (siswa.nama.isBlank()) namaError = "Nama wajib diisi"
        if (!siswa.email.matches(Regex("[^@]+@[^@]+\\.[^@]+"))) emailError = "Format email tidak valid"
        if (namaError != null || emailError != null) {
            _errorForm.value = ErrorForm(namaError, emailError)
            return
        }
        viewModelScope.launch {
            val adaEmail = dao.getSiswaByEmail(siswa.email)
            if (adaEmail != null && adaEmail.id != siswa.id) {
                _errorForm.value = ErrorForm(null, "Email sudah terdaftar")
                return@launch
            }
            if (siswa.nomorHp.isNotBlank()) {
                val adaHp = dao.getSiswaByNomorHp(siswa.nomorHp)
                if (adaHp != null && adaHp.id != siswa.id) {
                    _errorForm.value = ErrorForm(null, null, "Nomor HP sudah terdaftar")
                    return@launch
                }
            }
            dao.updateSiswa(siswa)
            _pesanUi.emit(PesanUi.TampilPesan("Data siswa diperbarui"))
            _errorForm.value = ErrorForm()
        }
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
    }

    fun setSearchFilter(filter: SearchFilter) {
        _searchFilter.value = filter
    }

    fun clearErrors() {
        _errorForm.value = ErrorForm()
    }

    companion object {
        fun factory(dao: SiswaDao): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    StudentViewModel(dao) as T
            }
    }
}

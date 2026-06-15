package com.example.register.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.example.register.data.Siswa
import com.example.register.viewmodel.StudentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: StudentViewModel) {
    var nama by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var nomorHp by remember { mutableStateOf("") }
    var siswaYangDipilih by remember { mutableStateOf<Siswa?>(null) }
    var tampilDialogHapus by remember { mutableStateOf(false) }
    var siswaAkanDihapus by remember { mutableStateOf<Siswa?>(null) }

    val siswaList by viewModel.siswaList.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchFilter by viewModel.searchFilter.collectAsState()
    val errorForm by viewModel.errorForm.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    LaunchedEffect(viewModel) {
        viewModel.pesanUi.collect { pesan ->
            when (pesan) {
                is StudentViewModel.PesanUi.TampilPesan -> {
                    snackbarHostState.showSnackbar(pesan.pesan)
                    nama = ""
                    email = ""
                    nomorHp = ""
                    siswaYangDipilih = null
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text("Registrasi Siswa")
                        Text(
                            text = "${siswaList.size} siswa terdaftar",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Spacer(Modifier.height(12.dp))
                val placeholder = when (searchFilter) {
                    StudentViewModel.SearchFilter.ALL   -> "Cari nama, email, atau nomor HP..."
                    StudentViewModel.SearchFilter.NAME  -> "Cari berdasarkan nama..."
                    StudentViewModel.SearchFilter.EMAIL -> "Cari berdasarkan email..."
                    StudentViewModel.SearchFilter.PHONE -> "Cari berdasarkan nomor HP..."
                }
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearch(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(placeholder) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.updateSearch("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudentViewModel.SearchFilter.entries.forEach { filter ->
                        val label = when (filter) {
                            StudentViewModel.SearchFilter.ALL   -> "Semua"
                            StudentViewModel.SearchFilter.NAME  -> "Nama"
                            StudentViewModel.SearchFilter.EMAIL -> "Email"
                            StudentViewModel.SearchFilter.PHONE -> "Nomor HP"
                        }
                        FilterChip(
                            selected = searchFilter == filter,
                            onClick = { viewModel.setSearchFilter(filter) },
                            label = { Text(label) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            item {
                FormInput(
                    nama = nama,
                    email = email,
                    nomorHp = nomorHp,
                    onNamaChange = { nama = it },
                    onEmailChange = { email = it },
                    onNomorHpChange = { nomorHp = it },
                    namaError = errorForm.namaError,
                    emailError = errorForm.emailError,
                    nomorHpError = errorForm.nomorHpError,
                    labelTombol = if (siswaYangDipilih == null) "Tambah Siswa" else "Simpan Perubahan",
                    modeEdit = siswaYangDipilih != null,
                    onTambahClick = {
                        if (siswaYangDipilih == null) {
                            viewModel.tambahSiswa(nama, email, nomorHp)
                        } else {
                            viewModel.editSiswa(
                                siswaYangDipilih!!.copy(nama = nama, email = email, nomorHp = nomorHp)
                            )
                        }
                    },
                    onBatal = {
                        siswaYangDipilih = null
                        nama = ""
                        email = ""
                        nomorHp = ""
                        viewModel.clearErrors()
                    }
                )
                Spacer(Modifier.height(20.dp))
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daftar Siswa",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Badge(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Text("${siswaList.size}")
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            if (siswaList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        TampilKosong(sedangMencari = searchQuery.isNotBlank())
                    }
                }
            } else {
                items(siswaList, key = { it.id }) { siswa ->
                    StudentItem(
                        siswa = siswa,
                        onEdit = {
                            siswaYangDipilih = siswa
                            nama = siswa.nama
                            email = siswa.email
                            nomorHp = siswa.nomorHp
                        },
                        onDelete = {
                            siswaAkanDihapus = siswa
                            tampilDialogHapus = true
                        }
                    )
                }
            }
        }

        if (tampilDialogHapus) {
            AlertDialog(
                onDismissRequest = { tampilDialogHapus = false },
                title = { Text("Hapus Siswa") },
                text = {
                    Text("Hapus ${siswaAkanDihapus?.nama} dari daftar? Tindakan ini tidak dapat dibatalkan.")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            siswaAkanDihapus?.let { viewModel.hapusSiswa(it) }
                            tampilDialogHapus = false
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) { Text("Hapus") }
                },
                dismissButton = {
                    TextButton(onClick = { tampilDialogHapus = false }) { Text("Batal") }
                }
            )
        }
    }
}

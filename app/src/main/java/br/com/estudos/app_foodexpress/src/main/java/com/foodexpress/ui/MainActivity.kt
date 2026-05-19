package com.foodexpress.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.foodexpress.R
import com.foodexpress.databinding.ActivityMainBinding
import com.foodexpress.utils.SessionManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // Se já estiver logado, pula para o histórico
        val session = SessionManager(this)
        if (session.isLoggedIn()) {
            val cliente = session.getCliente()!!
            val bundle = Bundle().apply {
                putString("clienteId",   cliente.id)
                putString("clienteNome", cliente.nome)
            }
            navController.navigate(R.id.historicoPedidosFragment, bundle)
        }
    }

    override fun onSupportNavigateUp(): Boolean =
        navController.navigateUp() || super.onSupportNavigateUp()
}

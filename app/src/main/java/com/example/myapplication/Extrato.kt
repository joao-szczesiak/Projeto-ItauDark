import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.myapplication.AppDatabase
import com.example.myapplication.Transacao
import kotlinx.coroutines.launch

@Composable
fun ExtratoScreen(navController: NavHostController) {
    // --- LÓGICA DO BANCO DE DADOS ---
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = AppDatabase.getDatabase(context).transacaoDao()
    val transacoes by dao.buscarTodasAsTransacoes().collectAsState(initial = emptyList())

    // --- INTERFACE GRÁFICA (UI) ---
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                }
                Text("Extrato", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = {
                scope.launch {
                    val isDebito = listOf(true, false).random()
                    val novaTransacao = Transacao(
                        titulo = if (isDebito) "Compra Online" else "PIX Recebido",
                        descricao = "Marketplace",
                        quantia = "R$ ${(10..100).random()},00",
                        date = "14 de Outubro",
                        isDebito = isDebito
                    )
                    dao.inserirTransacao(novaTransacao)
                }
            }) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar Transação")
            }
        }

        if (transacoes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Nenhuma transação. Adicione uma no '+'")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(transacoes) { transacao ->
                    TransacaoItem(transacao)
                }
            }
        }
    }
}

@Composable
fun TransacaoItem(transacao: Transacao) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(transacao.titulo, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Color.Black)
        Text(transacao.descricao, fontSize = 14.sp, color = Color.Gray)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(transacao.date, fontSize = 12.sp, color = Color.Gray)
            Text(
                text = transacao.quantia,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (transacao.isDebito) Color(0xFFE53935) else Color(0xFF43A047)
            )
        }
    }
    Divider(color = Color.LightGray, thickness = 0.5.dp, modifier = Modifier.padding(top = 8.dp))
}
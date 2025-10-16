import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.ShoppingCart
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
import com.example.myapplication.Cartao
import kotlinx.coroutines.launch

@Composable
fun CartoesScreen(navController: NavHostController) {
    // --- LÓGICA DO BANCO DE DADOS ---
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = AppDatabase.getDatabase(context).cartaoDao()
    val listaDeCartoes by dao.buscarTodosOsCartoes().collectAsState(initial = emptyList())

    // --- INTERFACE GRÁFICA (UI) ---
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                }
                Text("Cartões", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = {
                scope.launch {
                    val novoCartao = Cartao(
                        nome = "Cartão Digital",
                        ultimosDigitos = (1000..9999).random().toString(),
                        bandeira = "Visa",
                        corHex = "#CCCCCC"
                    )
                    dao.inserirCartao(novoCartao)
                }
            }) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar Cartão")
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFA500)),
            shape = RoundedCornerShape(16.dp)
        ) {
            if (listaDeCartoes.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(150.dp).padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Nenhum cartão. Adicione um no '+'", color = Color.White)
                }
            } else {
                LazyRow(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(listaDeCartoes) { cartao ->
                        CartaoItem(cartao = cartao, onCartaoDeleted = {
                            scope.launch { dao.deletarCartao(cartao) }
                        })
                    }
                }
            }
        }

        Text("Serviços", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ServiceCard(title = "Segurança", icon = Icons.Outlined.Lock)
            ServiceCard(title = "Carteiras", icon = Icons.Outlined.ShoppingCart)
            ServiceCard(title = "Solicitar...", icon = Icons.Default.ThumbUp)
        }
    }
}

@Composable
fun CartaoItem(cartao: Cartao, onCartaoDeleted: () -> Unit) {
    Card(
        modifier = Modifier.width(250.dp).height(150.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            IconButton(onClick = onCartaoDeleted, modifier = Modifier.align(Alignment.TopEnd)) {
                Icon(Icons.Default.Delete, contentDescription = "Deletar", tint = Color.Red)
            }
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(cartao.nome, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("**** **** **** ${cartao.ultimosDigitos}", fontSize = 14.sp)
                Text(cartao.bandeira, fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RowScope.ServiceCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(onClick = {}, modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F0F0))) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Color(0xFFFFA500), modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.Black)
        }
    }
}
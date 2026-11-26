# Programa-o_Mobile_P4_ADS
Para rodar o Sdk deve estar na versão 37  
DashComanda/  
├── app/  
│   ├── src/  
│   │   ├── main/  
│   │   │   ├── java/com/unipe/dashcomanda/  
│   │   │   │   ├── data/  
│   │   │   │   │   ├── local/  
│   │   │   │   │   │   ├── AppDatabase.kt          
│   │   │   │   │   │   ├── FuncionarioDao.kt      
│   │   │   │   │   │   ├── ProdutoDao.kt           
│   │   │   │   │   │   └── ComandaDao.kt          
│   │   │   │   │   ├── model/  
│   │   │   │   │   │   ├── Funcionario.kt          
│   │   │   │   │   │   ├── Produto.kt              
│   │   │   │   │   │   ├── Comanda.kt              
│   │   │   │   │   │   └── ItemComanda.kt          
│   │   │   │   │   └── repository/  
│   │   │   │   │       ├── AuthRepository.kt       
│   │   │   │   │       ├── ProdutoRepository.kt   
│   │   │   │   │       └── ComandaRepository.kt    
│   │   │   │   ├── ui/   
│   │   │   │   │   ├── auth/  
│   │   │   │   │   │   ├── LoginActivity.kt       
│   │   │   │   │   │   ├── CadastroActivity.kt    
│   │   │   │   │   │   └── AuthViewModel.kt  
│   │   │   │   │   ├── home/   
│   │   │   │   │   │   └── MainActivity.kt         
│   │   │   │   │   ├── pedido/  
│   │   │   │   │   │   ├── ComandarActivity.kt     
│   │   │   │   │   │   ├── ProdutoGridAdapter.kt   
│   │   │   │   │   │   └── ComandarViewModel.kt  
│   │   │   │   │   ├── comandas/    
│   │   │   │   │   │   ├── ComandasAbertasActivity.kt   
│   │   │   │   │   │   ├── DetalheComandaActivity.kt  
│   │   │   │   │   │   └── ComandaViewModel.kt  
│   │   │   │   │   ├── busca/    
│   │   │   │   │   │   └── BuscaMesaActivity.kt   
│   │   │   │   │   └── produto/  
│   │   │   │   │       └── CadastroProdutoActivity.kt  
│   │   │   │   └── util/   
│   │   │   │       └── CurrencyFormatter.kt        
│   │   │   ├── res/  
│   │   │   │   ├── layout/                        
│   │   │   │   ├── values/  
│   │   │   │   │   ├── colors.xml                 
│   │   │   │   │   ├── strings.xml                 
│   │   │   │   │   └── themes.xml                  
│   │   │   │   └── drawable/                      
│   │   │   └── AndroidManifest.xml  
│   └── build.gradle.kts                           

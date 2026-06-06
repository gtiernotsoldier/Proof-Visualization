package com.proofofvisualization.app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class ProofNode(
    val id: String,
    val label: String,
    val children: List<String>
)

@Serializable
data class ProofResult(
    val valid: Boolean,
    val message: String,
    val nodes: List<ProofNode>
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ProofVisualizerApp()
                }
            }
        }
    }
}

@Composable
fun ProofVisualizerApp() {
    var proofInput by remember { mutableStateOf("") }
    var resultJson by remember { mutableStateOf<String?>(null) }
    var proofResult by remember { mutableStateOf<ProofResult?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Proof Visualizer",
            fontSize = 24.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = proofInput,
            onValueChange = { proofInput = it },
            label = { Text("Enter proof") },
            placeholder = { Text("e.g., a=b; a+c=b+c") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                Log.d("ProofVisualizer", "Verifying proof: $proofInput")
                try {
                    val jsonResult = ProofEngine.parseProof(proofInput)
                    Log.d("ProofVisualizer", "Rust returned: $jsonResult")
                    resultJson = jsonResult
                    proofResult = Json.decodeFromString(jsonResult)
                } catch (e: Exception) {
                    Log.e("ProofVisualizer", "Error calling Rust: ${e.message}")
                    resultJson = "{\"valid\":false,\"message\":\"Error: ${e.message}\",\"nodes\":[]}"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Verify")
        }

        Spacer(modifier = Modifier.height(16.dp))

        resultJson?.let { json ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "Result: $json",
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Proof Tree Visualization:",
            fontSize = 18.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Canvas for drawing the proof tree (hardcoded demo data)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        ) {
            drawProofTreeDemo()
        }
    }
}

fun DrawScope.drawProofTreeDemo() {
    val centerX = size.width / 2
    
    // Draw root node
    drawNode(centerX, 50f, "Conclusion", Color.Blue)
    
    // Draw lines to children
    drawLine(
        color = Color.Gray,
        start = Offset(centerX, 90f),
        end = Offset(centerX - 100f, 150f),
        strokeWidth = 2f
    )
    drawLine(
        color = Color.Gray,
        start = Offset(centerX, 90f),
        end = Offset(centerX + 100f, 150f),
        strokeWidth = 2f
    )
    
    // Draw child nodes
    drawNode(centerX - 100f, 170f, "a = b", Color.Green)
    drawNode(centerX + 100f, 170f, "a + c = b + c", Color.Green)
    
    // Draw lines to grandchildren (demo)
    drawLine(
        color = Color.Gray,
        start = Offset(centerX - 100f, 210f),
        end = Offset(centerX - 150f, 260f),
        strokeWidth = 2f
    )
    drawLine(
        color = Color.Gray,
        start = Offset(centerX + 100f, 210f),
        end = Offset(centerX + 150f, 260f),
        strokeWidth = 2f
    )
    
    // Draw grandchild nodes
    drawNode(centerX - 150f, 280f, "Premise 1", Color.Cyan)
    drawNode(centerX + 150f, 280f, "Premise 2", Color.Cyan)
}

fun DrawScope.drawNode(x: Float, y: Float, label: String, color: Color) {
    val nodeWidth = 120f
    val nodeHeight = 40f
    
    // Draw rounded rectangle
    drawRoundRect(
        color = color,
        topLeft = Offset(x - nodeWidth / 2, y),
        size = androidx.compose.ui.geometry.Size(nodeWidth, nodeHeight),
        radius = 8f
    )
    
    // Note: Drawing text on Canvas requires more setup in real implementation
    // For demo, we just draw the colored boxes
}

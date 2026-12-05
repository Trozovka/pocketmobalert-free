package com.trozovka.pocketmobalert.core

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DiagramTeal = Color(0xFF26A69A)
private val DiagramOrange = Color(0xFFF4511E)

/**
 * Small picture for "How to use": the two phones and the signal between them.
 * Asked for by a tester (5 Dec 2026). Made only of boxes and text so it looks the same on every phone.
 */
@Composable
fun TwoPhonesDiagram() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = "Picture: your buddy's phone in Crew Mode sends a Bluetooth signal to your phone " +
                    "in Watch Mode. If the signal is lost, your phone sounds the alarm."
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            PhoneWithLabel("Crew", "Buddy's phone", "Crew Mode", "in the pocket, on deck")
            Column(
                modifier = Modifier.height(88.dp).padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("Bluetooth signal", fontSize = 11.sp)
                Text("- - - - - - - >", fontSize = 14.sp, color = DiagramTeal, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            PhoneWithLabel("Watch", "Your phone", "Watch Mode", "listens for the signal")
        }
        Text(
            "Signal lost = alarm on your phone",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = DiagramOrange,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PhoneWithLabel(inside: String, owner: String, mode: String, note: String) {
    Column(modifier = Modifier.width(112.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(width = 52.dp, height = 88.dp)
                .border(2.dp, LocalContentColor.current, RoundedCornerShape(9.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(inside, fontSize = 11.sp, color = DiagramTeal, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        Text(owner, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(mode, fontSize = 12.sp, color = DiagramTeal, textAlign = TextAlign.Center)
        Text(note, fontSize = 11.sp, textAlign = TextAlign.Center)
    }
}

package com.grantbingham.swapmeet.ui.previews

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.grantbingham.swapmeet.model.User
import com.grantbingham.swapmeet.ui.screens.ContactCard
import com.grantbingham.swapmeet.ui.screens.EditProfileDialog
import com.grantbingham.swapmeet.ui.screens.ProfileScreen
import com.grantbingham.swapmeet.ui.screens.RatingBar
import com.grantbingham.swapmeet.ui.screens.RatingDialog
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    SwapMeetTheme {
        ProfileScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun EditProfileDialogPreview() {
    SwapMeetTheme {
        EditProfileDialog(
            user = User(
                id = "user1",
                name = "Grant Bingham",
                email = "gbingham18@gmail.com",
                phone = "(512) 555-0147",
            ),
            onDismiss = {},
            onSave = { _, _, _ -> },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ContactCardPreview() {
    SwapMeetTheme {
        ContactCard(
            user = User(
                id = "user1",
                name = "Grant Bingham",
                email = "gbingham18@gmail.com",
                phone = "(512) 555-0147",
                rating = 4.5f,
                totalRatings = 12,
            ),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RatingBarPreview() {
    SwapMeetTheme {
        RatingBar(rating = 4.5f, totalRatings = 12)
    }
}

@Preview(showBackground = true)
@Composable
fun RatingDialogPreview() {
    SwapMeetTheme {
        RatingDialog(
            otherUserName = "Alex Rivera",
            onRate = {},
            onDismiss = {},
        )
    }
}

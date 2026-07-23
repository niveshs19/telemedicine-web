package com.example.telemedicine.data

data class EducationVideo(
    val id: String,
    val categoryName: String,
    val title: String,
    val thumbnailUrl: String,
    val videoUrl: String,
    val duration: String
)

object VideoRepository {
    val videos = listOf(
        EducationVideo(
            id = "v1",
            categoryName = "Wound Care",
            title = "How to Clean & Care for a Wound",
            thumbnailUrl = "https://images.unsplash.com/photo-1583324113626-70df0f4deaab?auto=format&fit=crop&w=600&q=80",
            videoUrl = "https://www.youtube.com/watch?v=S9V0X2Xp_pw",
            duration = "02:15"
        ),
        EducationVideo(
            id = "v2",
            categoryName = "Wound Care",
            title = "Wound Dressing & Bandaging Tutorial",
            thumbnailUrl = "https://images.unsplash.com/photo-1631556094593-c97ee22db144?auto=format&fit=crop&w=600&q=80",
            videoUrl = "https://www.youtube.com/watch?v=4k5pms_S63M",
            duration = "05:20"
        ),
        EducationVideo(
            id = "v3",
            categoryName = "CPR Basics",
            title = "Hands-Only CPR Technique",
            thumbnailUrl = "https://images.unsplash.com/photo-1516841273335-e39b37888115?auto=format&fit=crop&w=600&q=80",
            videoUrl = "https://www.youtube.com/watch?v=M4ACYp75mjU",
            duration = "02:45"
        ),
        EducationVideo(
            id = "v4",
            categoryName = "CPR Basics",
            title = "Adult CPR First Aid Step-by-Step",
            thumbnailUrl = "https://images.unsplash.com/photo-1532938911079-1b06ac7ce122?auto=format&fit=crop&w=600&q=80",
            videoUrl = "https://www.youtube.com/watch?v=-YqkOcpXCEw",
            duration = "03:30"
        ),
        EducationVideo(
            id = "v5",
            categoryName = "Managing Burns",
            title = "First Aid & Emergency Treatment for Burns",
            thumbnailUrl = "https://images.unsplash.com/photo-1603555500585-78326253459c?auto=format&fit=crop&w=600&q=80",
            videoUrl = "https://www.youtube.com/watch?v=O1K_HeCQY_E",
            duration = "03:15"
        ),
        EducationVideo(
            id = "v6",
            categoryName = "Preventive Health",
            title = "Preventive Health & Hygiene Guide",
            thumbnailUrl = "https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?auto=format&fit=crop&w=600&q=80",
            videoUrl = "https://www.youtube.com/watch?v=xO_u1kHjJkQ",
            duration = "05:00"
        )
    )

    fun getVideosByCategory(category: String): List<EducationVideo> {
        return videos.filter { it.categoryName == category }
    }
}

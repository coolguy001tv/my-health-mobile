package com.coolguy.health.ui

data class GuideImageSpec(
    val assetPath: String,
    val contentDescription: String,
    val startLabel: String,
    val endLabel: String,
)

data class GuideAction(
    val title: String,
    val dose: String,
    val benefit: String? = null,
    val image: GuideImageSpec? = null,
    val steps: List<String> = emptyList(),
    val keyPoints: List<String> = emptyList(),
    val commonMistakes: List<String> = emptyList(),
    val caution: String? = null,
    val paragraphs: List<String> = emptyList(),
)

object MicroBreakGuideContent {

    const val TITLE = "微休息动作指南"
    const val DISCLAIMER = "本页是一般动作提示，不用于诊断或治疗。"
    const val STOP_NOTE =
        "如出现疼痛、眩晕、手臂麻木等不适，请停止，不要勉强；持续不适时咨询专业人员。"

    private val chinTuckImage = GuideImageSpec(
        assetPath = "micro_break_guide/chin_tuck.webp",
        contentDescription = "收下巴动作示范：左右并排的真人侧面照，左侧为起始姿势，右侧为下巴轻轻向后收的结束姿势",
        startLabel = "坐直，眼睛平视",
        endLabel = "下巴轻轻向后收",
    )

    private val scapularRetractionImage = GuideImageSpec(
        assetPath = "micro_break_guide/scapular_retraction.webp",
        contentDescription = "肩胛后缩动作示范：左右并排的背面插图，左侧肩膀放松，右侧红色箭头指向肩胛骨向内收的结束姿势",
        startLabel = "坐直，肩膀放松",
        endLabel = "肩胛骨向后、向下轻收",
    )

    val actions: List<GuideAction> = listOf(
        GuideAction(
            title = "收下巴",
            dose = "每次 5–10 秒 · 5 次",
            benefit = "主要练颈前深层的稳定肌群，帮助头颈更稳地保持直立。对久坐时头前伸、颈后发紧可能有帮助；不能用来治疗颈椎病或头痛。",
            image = chinTuckImage,
            steps = listOf(
                "坐在椅子上，坐直，双脚自然着地，眼睛平视前方。",
                "头不要上下点；把下巴轻轻向后收，像要做出双下巴，后颈有向上延伸的感觉。",
                "保持约 5–10 秒，放松回起始位，重复 5 次。全程自然呼吸。",
            ),
            keyPoints = listOf(
                "眼睛保持平视，不是低头。",
                "轻轻向后收，不是用力把下巴压进脖子。",
                "肩膀放松，不耸肩，不憋气。",
            ),
            commonMistakes = listOf(
                "把收下巴做成低头。",
                "幅度太大或用蛮力。",
                "耸肩、屏住呼吸。",
            ),
            caution = STOP_NOTE,
        ),
        GuideAction(
            title = "肩胛后缩",
            dose = "保持 10 秒",
            benefit = "主要练肩胛骨周围的肌肉，帮助肩胛骨更稳地贴着胸廓。对久坐后含胸、圆肩、肩背发紧可能有帮助；不能替代肩颈疼痛的诊疗。",
            image = scapularRetractionImage,
            steps = listOf(
                "坐在椅子上，坐直，肩膀自然放松，双臂自然下垂。",
                "两侧肩胛骨轻轻向后、向下收，像把肩胛骨放进后裤袋；不要耸肩，也不要刻意挺胸。",
                "保持约 10 秒，自然呼吸，然后放松。",
            ),
            keyPoints = listOf(
                "肩膀远离耳朵，不要耸肩。",
                "腰背自然直立，不前倾、不塌腰。",
                "轻轻收住就好，不用夹到发酸或发抖。",
            ),
            commonMistakes = listOf(
                "用力往中间死夹。",
                "耸肩，或靠挺胸、塌腰代偿。",
                "憋气。",
            ),
            caution = STOP_NOTE,
        ),
        GuideAction(
            title = "远眺 20 秒",
            dose = "20 秒",
            paragraphs = listOf(
                "把视线从屏幕上移开，望向约 6 米以外的远处物体，持续 20 秒；看远时自然地多眨几次眼。",
                "这是缓解数字用眼疲劳的日常习惯，不是近视的预防或治疗手段。",
            ),
        ),
        GuideAction(
            title = "起身 2 分钟",
            dose = "2 分钟",
            paragraphs = listOf(
                "站起来离开椅子，走动几步、去接杯水、走到窗边，或做几下轻柔伸展，约 2 分钟。以轻松舒适为度，不必突然做剧烈运动。",
                "这是打断久坐的小活动，不能抵消其余时间的久坐，也不能代替规律运动。",
            ),
        ),
    )

    val contentSources: List<String> = listOf(
        "NHS Liverpool University Hospitals · Work Stretches（2024）",
        "NHS Whittington Health · Back and Neck Pain",
        "NHS Cambridge University Hospitals · Neck exercises and advice",
        "NHS Cambridge University Hospitals · Scapular stabilisation exercises",
        "美国眼科学会 AAO · 数字眼疲劳与用眼休息建议",
        "世界卫生组织 WHO · 身体活动与久坐行为指南（2020）",
    )

    val imageSources: List<String> = listOf(
        "收下巴图：Summit Orthopedics · Retraction / Chin Tuck",
        "肩胛后缩图：HealthCentral · Scapular Squeeze",
    )
}

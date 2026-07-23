package com.example.data.ai

import com.example.data.model.RecognitionResult

data class PresetSample(
    val id: String,
    val subject: String,
    val title: String,
    val tag: String,
    val result: RecognitionResult
)

object SampleMistakes {
    val presets = listOf(
        PresetSample(
            id = "math_1",
            subject = "数学",
            title = "二次函数在闭区间上的最值与对称轴讨论",
            tag = "高中数学·函数与方程",
            result = RecognitionResult(
                subject = "数学",
                grade = "高中",
                knowledgePoint = "二次函数闭区间最值与对称轴",
                originalQuestion = "已知二次函数 f(x) = x² - 4x + 3，求函数在闭区间 [0, 3] 上的最大值和最小值。",
                originalAnalysis = "错因分析：解题时盲目套用公式求得顶点 (2, -1)，但未验证对称轴 x = 2 是否落在指定闭区间 [0, 3] 内，且计算区间端点时算错 f(0) 的值。",
                originalAnswer = "最小值为 -1（在 x = 2 处取到），最大值为 3（在 x = 0 处取到）。"
            )
        ),
        PresetSample(
            id = "phys_1",
            subject = "物理",
            title = "牛顿第二定律与摩擦力受力正交分解",
            tag = "高中物理·动力学",
            result = RecognitionResult(
                subject = "物理",
                grade = "高中",
                knowledgePoint = "牛顿第二定律与滑动摩擦力",
                originalQuestion = "如图所示，质量 m = 2kg 的物体在水平拉力 F = 10N 作用下沿水平面做匀加速直线运动。已知动摩擦因数 μ = 0.2，重力加速度 g = 10m/s²。求物体的加速度 a。",
                originalAnalysis = "错因分析：受力分析漏掉了地面的滑动摩擦力 f = μmg，直接使用 F = ma 求解，导致结果错误。",
                originalAnswer = "滑动摩擦力 f = μmg = 4N，由牛顿第二定律 F - f = ma 得加速度 a = (10 - 4)/2 = 3 m/s²。"
            )
        ),
        PresetSample(
            id = "eng_1",
            subject = "英语",
            title = "非谓语动词作定语与非限制性定语从句",
            tag = "高中英语·语法错题",
            result = RecognitionResult(
                subject = "英语",
                grade = "高中",
                knowledgePoint = "非谓语动词与定语从句",
                originalQuestion = "The student ______ (study) in the library yesterday came from Canada, ______ surprised all of us.",
                originalAnalysis = "错因分析：第一空误填 studied 导致单句出现双谓语；第二空误填 that，忽视了逗号隔开的非限制性定语从句中禁用 that 的语法规则。",
                originalAnswer = "第一空填 studying（现在分词作后置定语）；第二空填 which（引导非限制性定语从句指代全句）。"
            )
        ),
        PresetSample(
            id = "chem_1",
            subject = "化学",
            title = "歧化氧化还原反应中电子转移与比例计算",
            tag = "高中化学·化学反应",
            result = RecognitionResult(
                subject = "化学",
                grade = "高中",
                knowledgePoint = "歧化氧化还原与电子转移计算",
                originalQuestion = "在反应 3S + 6KOH = 2K₂S + K₂SO₃ + 3H₂O 中，氧化剂与还原剂的物质的量之比为（  ）。",
                originalAnalysis = "错因分析：对歧化反应中同种元素化合价既升高又降低理解不清，错误地将总硫元素当作还原剂计算。",
                originalAnswer = "氧化剂（生成 K₂S 的 2mol S）与还原剂（生成 K₂SO₃ 的 1mol S）的物质的量之比为 2 : 1。"
            )
        )
    )
}

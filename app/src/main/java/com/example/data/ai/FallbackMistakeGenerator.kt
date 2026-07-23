package com.example.data.ai

import com.example.data.model.RecognitionResult
import com.example.data.model.VariantQuestion

object FallbackMistakeGenerator {

    fun getMockRecognition(subject: String, knowledgePoint: String): RecognitionResult {
        return when (subject) {
            "物理" -> RecognitionResult(
                subject = "物理",
                grade = "高中",
                knowledgePoint = "牛顿第二定律与摩擦力分析",
                originalQuestion = "如图所示，质量 m = 2kg 的物体在水平拉力 F = 10N 作用下沿水平面做匀加速直线运动。已知动摩擦因数 μ = 0.2，g = 10m/s²。求物体的加速度 a。",
                originalAnalysis = "分析：对物体进行受力分析：水平方向拉力 F 与滑动摩擦力 f，竖直方向重力与支持力平衡。f = μmg = 0.2 × 2 × 10 = 4N。由牛顿第二定律 F - f = ma 得 a = (10 - 4) / 2 = 3 m/s²。",
                originalAnswer = "a = 3 m/s²"
            )
            "英语" -> RecognitionResult(
                subject = "英语",
                grade = "高中",
                knowledgePoint = "非谓语动词与定语从句",
                originalQuestion = "The student ______ (study) in the library yesterday came from Canada, ______ surprised all of us.",
                originalAnalysis = "分析：第一空为现在分词短语作后置定语，修饰 student，用 studying；第二空为非限制性定语从句，指代前面一整件事，引导词用 which。",
                originalAnswer = "studying; which"
            )
            "化学" -> RecognitionResult(
                subject = "化学",
                grade = "高中",
                knowledgePoint = "氧化还原反应与电子转移",
                originalQuestion = "在反应 3S + 6KOH = 2K₂S + K₂SO₃ + 3H₂O 中，氧化剂与还原剂的物质的量之比为（  ）。",
                originalAnalysis = "分析：化合价变化分析：S元素从 0 升高到 +4 (K₂SO₃，做还原剂)，同时从 0 降低到 -2 (K₂S，做氧化剂)。生成 2mol K₂S (转移 4mol 电子，做氧化剂) 与 1mol K₂SO₃ (转移 4mol 电子，做还原剂)。故氧化剂:还原剂 = 2:1。",
                originalAnswer = "2 : 1"
            )
            else -> RecognitionResult(
                subject = "数学",
                grade = "高中",
                knowledgePoint = "二次函数在闭区间上的最值",
                originalQuestion = "已知二次函数 f(x) = x² - 4x + 3，求函数在闭区间 [0, 3] 上的最大值和最小值。",
                originalAnalysis = "分析：对称轴为 x = 2。由于对称轴 x = 2 在区间 [0, 3] 内部，顶点 (2, -1) 即为最小值。区间端点 f(0) = 3，f(3) = 0。最大值为 f(0) = 3。",
                originalAnswer = "最小值 -1，最大值 3"
            )
        }
    }

    fun generateFallbackVariants(
        questionText: String,
        subject: String,
        knowledgePoint: String
    ): List<VariantQuestion> {
        return when {
            subject.contains("物") -> listOf(
                VariantQuestion(
                    index = 1,
                    title = "变式训练一（同类巩固·已知加速度求拉力）",
                    question = "质量 m = 3kg 的木箱放在水平地面上，已知动摩擦因数 μ = 0.3，g = 10m/s²。若要使木箱获得 a = 2m/s² 的向右加速度，求所施加的水平拉力 F 的大小。",
                    answer = "F = 15N",
                    analysis = "【解题步骤】\n1. 滑动摩擦力 f = μmg = 0.3 × 3 × 10 = 9N。\n2. 根据牛顿第二定律 F - f = ma，得 F = f + ma = 9 + 3 × 2 = 15N。",
                    errorPoints = "【易错点警示】部分学生计算摩擦力时忘记乘以重力加速度 g，或将摩擦力方向与加速度方向搞混。"
                ),
                VariantQuestion(
                    index = 2,
                    title = "变式训练二（条件转换·斜向上拉力摩擦力变化）",
                    question = "质量 m = 4kg 的物体放在水平面上，受与水平方向成 37° 角斜向向上的拉力 F = 20N 作用而做匀速直线运动。求物体与地面间的动摩擦因数 μ。（sin37°=0.6, cos37°=0.8, g=10m/s²）",
                    answer = "μ ≈ 0.5",
                    analysis = "【解题步骤】\n1. 对拉力正交分解：F_x = F cos37° = 16N, F_y = F sin37° = 12N。\n2. 竖直方向平衡：N + F_y = mg ⇒ N = 40 - 12 = 28N（注意支持力减小了！）。\n3. 水平匀速：F_x = f = μN ⇒ 16 = μ × 28 ⇒ μ = 16/28 ≈ 0.57。",
                    errorPoints = "【易错点警示】致命误区：直接将支持力设为 N = mg。斜向上拉力有竖直分力，支持力 N = mg - F sinθ！"
                ),
                VariantQuestion(
                    index = 3,
                    title = "变式训练三（综合拔高·撤去外力后的运动）",
                    question = "质量 m = 2kg 的物体在 F = 12N 的水平拉力下由静止开始运动，已知 μ = 0.2，2s 后撤去拉力 F。求撤去拉力后物体还能滑行多久才能停下？（g = 10m/s²）",
                    answer = "t₂ = 4s",
                    analysis = "【解题步骤】\n1. 前 2s：f = μmg = 4N，a₁ = (F-f)/m = (12-4)/2 = 4m/s²。2s 末速度 v = a₁t₁ = 8m/s。\n2. 撤去 F 后：只有摩擦力 f = 4N，减速度 a₂ = f/m = 2m/s²。\n3. 滑行时间 t₂ = v / a₂ = 8 / 2 = 4s。",
                    errorPoints = "【易错点警示】易错点在于认为撤去外力后物体立刻停止，忽视了惯性与摩擦阻力减速过程。"
                )
            )

            subject.contains("英") -> listOf(
                VariantQuestion(
                    index = 1,
                    title = "变式训练一（同类巩固·分词作定语）",
                    question = "The report ______ (publish) in the newspaper yesterday caused a heated discussion among the public.",
                    answer = "published",
                    analysis = "【解析】句中已有谓语动词 caused，此处 publish 需要用非谓语形式。report 与 publish 是被动关系，且动作已完成，故填过去分词 published 作后置定语。",
                    errorPoints = "【易错点警示】混淆现在分词与过去分词。主动/进行用 publishing，被动/完成用 published。"
                ),
                VariantQuestion(
                    index = 2,
                    title = "变式训练二（条件转换·定语从句先行词为整句）",
                    question = "He passed the national math competition with high scores, ______ made his parents extremely proud.",
                    answer = "which",
                    analysis = "【解析】非限制性定语从句，先行词是前面整个句子“他以高分通过全国数学竞赛”，关系代词在从句中作主语，用 which。",
                    errorPoints = "【易错点警示】误选 that。在非限制性定语从句（有逗号隔开）中绝对不能使用 that！"
                ),
                VariantQuestion(
                    index = 3,
                    title = "变式训练三（综合拔高·独立主格结构）",
                    question = "______ (weather, permit), we will go for a picnic in the suburban forest park this Sunday morning.",
                    answer = "Weather permitting",
                    analysis = "【解析】permit 与逻辑主语 weather 之间是主动关系。由于 weather 与主句主语 we 不一致，需构成独立主格结构“名词 + 现在分词”。",
                    errorPoints = "【易错点警示】误写成 If weather permits 时忘记加连词 if，或者将 weather 改成了 否定主语。"
                )
            )

            subject.contains("化") -> listOf(
                VariantQuestion(
                    index = 1,
                    title = "变式训练一（同类巩固·歧化反应计算）",
                    question = "在反应 Cl₂ + 2NaOH = NaCl + NaClO + H₂O 中，当有 1mol Cl₂ 完全反应时，转移的电子数为（  ）mol。",
                    answer = "1 mol",
                    analysis = "【解析】Cl₂ 中 Cl 化合价为 0，生成 1mol NaCl (-1价) 降低1价，生成 1mol NaClO (+1价) 升高1价。1mol Cl₂ 反应转移 1mol 电子。",
                    errorPoints = "【易错点警示】误认为转移 2mol 电子。歧化反应中同一种元素一部分升高一部分降低，转移电子数看单一方向化合价变化。"
                ),
                VariantQuestion(
                    index = 2,
                    title = "变式训练二（条件转换·氧化还原强弱判断）",
                    question = "已知反应① 2Fe³⁺ + 2I⁻ = 2Fe²⁺ + I₂；反应② 2Fe²⁺ + Cl₂ = 2Fe³⁺ + 2Cl⁻。则氧化性由强到弱的顺序为（  ）。",
                    answer = "Cl₂ > Fe³⁺ > I₂",
                    analysis = "【解析】根据氧化剂氧化性强于氧化产物：由①得 Fe³⁺ > I₂；由②得 Cl₂ > Fe³⁺。综合得出 Cl₂ > Fe³⁺ > I₂。",
                    errorPoints = "【易错点警示】将氧化剂与还原剂混淆，记住口诀“左强右弱，氧化剂>氧化产物”。"
                ),
                VariantQuestion(
                    index = 3,
                    title = "变式训练三（综合拔高·守恒法配平）",
                    question = "配平氧化还原方程式：__ Cu + __ HNO₃(稀) = __ Cu(NO₃)₂ + __ NO↑ + __ H₂O",
                    answer = "3Cu + 8HNO₃ = 3Cu(NO₃)₂ + 2NO↑ + 4H₂O",
                    analysis = "【解析】Cu: 0 → +2 (升2价)；N: +5 → +2 (降3价)。升降最小公倍数为 6。故 Cu 前填 3，NO 前填 2。结合氮原子守恒HNO₃前填 8，H₂O 前填 4。",
                    errorPoints = "【易错点警示】忘记部分 HNO₃ 表现酸性生成 Cu(NO₃)₂，导致 HNO₃ 系数误填为 2 而不是 8。"
                )
            )

            else -> listOf(
                VariantQuestion(
                    index = 1,
                    title = "变式训练一（同类巩固·对称轴在闭区间内）",
                    question = "已知函数 f(x) = x² - 6x + 5，求 f(x) 在闭区间 [1, 5] 上的最大值与最小值。",
                    answer = "最小值 -4，最大值 0",
                    analysis = "【解题步骤】\n1. 对称轴方程为 x = -(-6)/(2×1) = 3。\n2. 对称轴 x = 3 属于 [1, 5]，顶点 (3, f(3)) 即为最小值：f(3) = 9 - 18 + 5 = -4。\n3. 计算端点值：f(1) = 1 - 6 + 5 = 0，f(5) = 25 - 30 + 5 = 0。\n4. 最大值为 0，最小值为 -4。",
                    errorPoints = "【易错点警示】误将区间端点代入后直接当作最值，忽略了二次函数顶点极值点。"
                ),
                VariantQuestion(
                    index = 2,
                    title = "变式训练二（条件转换·对称轴在闭区间外）",
                    question = "求函数 f(x) = x² - 2x + 3 在区间 [2, 4] 上的最大值和最小值。",
                    answer = "最小值 3，最大值 11",
                    analysis = "【解题步骤】\n1. 对称轴为 x = 1。\n2. 在区间 [2, 4] 上，x ≥ 2，对称轴在区间左侧，因此 f(x) 在 [2, 4] 上单调递增。\n3. 最小值在左端点 f(2) = 4 - 4 + 3 = 3；最大值在右端点 f(4) = 16 - 8 + 3 = 11。",
                    errorPoints = "【易错点警示】机械套用“顶点即最小值”，没检查顶点 x=1 是否在 [2, 4] 范围内！"
                ),
                VariantQuestion(
                    index = 3,
                    title = "变式训练三（综合拔高·含参数对称轴分类讨论）",
                    question = "已知函数 f(x) = x² - 2ax + 1 在区间 [0, 2] 上的最小值为 -3，求实数 a 的值。",
                    answer = "a = 2",
                    analysis = "【解题步骤】\n对称轴为 x = a。\n1. 当 a < 0 时，在 [0, 2] 上递增，最小值 f(0) = 1 ≠ -3 (无解)。\n2. 当 0 ≤ a ≤ 2 时，最小值在顶点 f(a) = -a² + 1 = -3 ⇒ a² = 4 ⇒ a = 2。\n3. 当 a > 2 时，在 [0, 2] 上递减，最小值 f(2) = 5 - 4a = -3 ⇒ 4a = 8 ⇒ a = 2 (与 a > 2 矛盾)。\n综上，a = 2。",
                    errorPoints = "【易错点警示】缺乏分类讨论意识，只考虑了顶点在区间内的情况而漏查边界逻辑验证。"
                )
            )
        }
    }
}

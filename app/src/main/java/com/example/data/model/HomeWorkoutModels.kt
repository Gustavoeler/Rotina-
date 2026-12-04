package com.example.data.model

enum class HomeWorkoutMode(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationLabel: String
) {
    QUEIMA(
        id = "QUEIMA",
        title = "Queima",
        subtitle = "Circuito com cardio para acelerar gasto calórico",
        durationLabel = "15 min"
    ),
    PEITO_OMBROS(
        id = "PEITO_OMBROS",
        title = "Foco Peito e Ombros",
        subtitle = "Variações de flexão e pike para prioridade superior",
        durationLabel = "16 min"
    ),
    ABDOMEN(
        id = "ABDOMEN",
        title = "Abdômen",
        subtitle = "Core firme, postura e definição sem sobrecarregar ombros",
        durationLabel = "12 min"
    )
}

enum class ExercisePoseType {
    PUSHUP,
    PIKE_PUSHUP,
    PLANK,
    PLANK_SHOULDER_TAP,
    SQUAT,
    LUNGE,
    CRUNCH,
    LEG_RAISE,
    JUMPING_JACK,
    MOUNTAIN_CLIMBER,
    BURPEE
}

data class HomeExercise(
    val key: String,
    val name: String,
    val targetMuscle: String,
    val isPriority: Boolean,
    val sets: Int,
    val defaultReps: Int,
    val defaultSeconds: Int,
    val isTimed: Boolean,
    val postureCue: String,
    val progressionThresholdReps: Int,
    val progressionAdvice: String,
    val poseType: ExercisePoseType
)

object HomeWorkoutCatalog {
    val allExercises = listOf(
        HomeExercise(
            key = "flexao_inclinada",
            name = "Flexão Inclinada",
            targetMuscle = "Peito Superior",
            isPriority = true,
            sets = 3,
            defaultReps = 12,
            defaultSeconds = 40,
            isTimed = false,
            postureCue = "Mãos apoiadas em superfície firme e elevada. Desça o peito em direção ao apoio mantendo cotovelos a 45° e abdômen contraído.",
            progressionThresholdReps = 18,
            progressionAdvice = "Você superou 18 repetições! Evolua para Flexão Normal no chão ou adicione +1 série.",
            poseType = ExercisePoseType.PUSHUP
        ),
        HomeExercise(
            key = "flexao_normal",
            name = "Flexão Normal",
            targetMuscle = "Peito",
            isPriority = true,
            sets = 3,
            defaultReps = 12,
            defaultSeconds = 40,
            isTimed = false,
            postureCue = "Corpo em linha reta da cabeça aos calcanhares. Desça controlando em 2s sem deixar o quadril cair e empurre firme.",
            progressionThresholdReps = 16,
            progressionAdvice = "Ótimo controle! Evolua para Flexão Diamante ou aumente para 4 séries.",
            poseType = ExercisePoseType.PUSHUP
        ),
        HomeExercise(
            key = "flexao_diamante",
            name = "Flexão Diamante",
            targetMuscle = "Peito Interno e Tríceps",
            isPriority = true,
            sets = 3,
            defaultReps = 8,
            defaultSeconds = 40,
            isTimed = false,
            postureCue = "Mãos próximas formando um triângulo abaixo do peito. Mantenha escápulas estáveis e cotovelos próximos ao tronco.",
            progressionThresholdReps = 14,
            progressionAdvice = "Meta batida! Adicione pausa de 2 segundos embaixo ou faça +1 série.",
            poseType = ExercisePoseType.PUSHUP
        ),
        HomeExercise(
            key = "flexao_pike",
            name = "Flexão Pike (Ombros)",
            targetMuscle = "Ombros",
            isPriority = true,
            sets = 3,
            defaultReps = 10,
            defaultSeconds = 40,
            isTimed = false,
            postureCue = "Quadril alto formando um V invertido. Flexione os cotovelos levando o topo da cabeça à frente das mãos, focando nos deltoides.",
            progressionThresholdReps = 13,
            progressionAdvice = "Excelente força de ombros! Eleve os pés em um degrau/sofá ou aumente para 4 séries.",
            poseType = ExercisePoseType.PIKE_PUSHUP
        ),
        HomeExercise(
            key = "prancha_toque_ombro",
            name = "Prancha com Toque no Ombro",
            targetMuscle = "Ombros e Core",
            isPriority = true,
            sets = 3,
            defaultReps = 16,
            defaultSeconds = 40,
            isTimed = true,
            postureCue = "Base firme com pés afastados na largura dos ombros. Toque o ombro oposto alternadamente sem girar o quadril.",
            progressionThresholdReps = 24,
            progressionAdvice = "Core muito estável! Reduza o afastamento dos pés ou adicione +1 série.",
            poseType = ExercisePoseType.PLANK_SHOULDER_TAP
        ),
        HomeExercise(
            key = "polichinelo",
            name = "Polichinelo",
            targetMuscle = "Cardio / Corpo Todo",
            isPriority = false,
            sets = 3,
            defaultReps = 30,
            defaultSeconds = 40,
            isTimed = true,
            postureCue = "Aterrisse leve na ponta dos pés, joelhos destravados e braços estendidos acima da cabeça em ritmo constante.",
            progressionThresholdReps = 45,
            progressionAdvice = "Excelente fôlego! Aumente o bloco ativo para 45s ou reduza o descanso para 15s.",
            poseType = ExercisePoseType.JUMPING_JACK
        ),
        HomeExercise(
            key = "agachamento_livre",
            name = "Agachamento Livre",
            targetMuscle = "Pernas e Glúteos",
            isPriority = false,
            sets = 3,
            defaultReps = 18,
            defaultSeconds = 40,
            isTimed = false,
            postureCue = "Pés na largura dos ombros, joelhos alinhados com a ponta dos pés, coluna neutra e quadril para trás.",
            progressionThresholdReps = 25,
            progressionAdvice = "Pernas fortes! Faça agachamento com pausa de 2s embaixo ou +1 série.",
            poseType = ExercisePoseType.SQUAT
        ),
        HomeExercise(
            key = "afundo",
            name = "Afundo Alternado",
            targetMuscle = "Pernas e Glúteos",
            isPriority = false,
            sets = 3,
            defaultReps = 16,
            defaultSeconds = 40,
            isTimed = false,
            postureCue = "Dê um passo firme à frente, tronco ereto, joelho de trás descendo próximo ao chão sem bater.",
            progressionThresholdReps = 22,
            progressionAdvice = "Ótimo equilíbrio! Adicione tempo de descida de 3 segundos ou +1 série.",
            poseType = ExercisePoseType.LUNGE
        ),
        HomeExercise(
            key = "mountain_climber",
            name = "Mountain Climber",
            targetMuscle = "Abdômen e Cardio",
            isPriority = false,
            sets = 3,
            defaultReps = 24,
            defaultSeconds = 40,
            isTimed = true,
            postureCue = "Ombros alinhados sobre os punhos, coluna reta. Traga os joelhos em direção ao peito sem elevar o quadril.",
            progressionThresholdReps = 36,
            progressionAdvice = "Ritmo forte! Aumente para 45s ativo ou +1 volta no circuito.",
            poseType = ExercisePoseType.MOUNTAIN_CLIMBER
        ),
        HomeExercise(
            key = "burpee",
            name = "Burpee Controlado",
            targetMuscle = "Cardio / Metabólico",
            isPriority = false,
            sets = 3,
            defaultReps = 10,
            defaultSeconds = 40,
            isTimed = true,
            postureCue = "Agache com controle, leve os pés atrás mantendo o core travado, retorne com os pés firmes e salte suave.",
            progressionThresholdReps = 14,
            progressionAdvice = "Condicionamento subindo! Adicione +2 repetições por série ou +1 volta.",
            poseType = ExercisePoseType.BURPEE
        ),
        HomeExercise(
            key = "abdominal_reto",
            name = "Abdominal Reto",
            targetMuscle = "Abdômen Superior",
            isPriority = false,
            sets = 3,
            defaultReps = 16,
            defaultSeconds = 40,
            isTimed = false,
            postureCue = "Lombar apoiada no chão, queixo afastado do peito. Eleve os ombros contraindo o abdômen sem puxar o pescoço.",
            progressionThresholdReps = 24,
            progressionAdvice = "Core evoluindo! Segure 1s no topo da contração ou faça +1 série.",
            poseType = ExercisePoseType.CRUNCH
        ),
        HomeExercise(
            key = "abdominal_infra",
            name = "Abdominal Infra",
            targetMuscle = "Abdômen Inferior",
            isPriority = false,
            sets = 3,
            defaultReps = 14,
            defaultSeconds = 40,
            isTimed = false,
            postureCue = "Mãos ao lado do quadril, lombar colada ao solo. Desça as pernas devagar até o ponto em que a lombar não arqueie.",
            progressionThresholdReps = 20,
            progressionAdvice = "Excelente controle pélvico! Mantenha as pernas mais estendidas ou faça +1 série.",
            poseType = ExercisePoseType.LEG_RAISE
        ),
        HomeExercise(
            key = "prancha",
            name = "Prancha Isométrica",
            targetMuscle = "Core Completo",
            isPriority = false,
            sets = 3,
            defaultReps = 45,
            defaultSeconds = 45,
            isTimed = true,
            postureCue = "Antebraços no solo, cotovelos abaixo dos ombros, glúteos e abdômen contraídos mantendo alinhamento neutro.",
            progressionThresholdReps = 60,
            progressionAdvice = "Passou de 60s! Evolua para 4 séries ou adicione prancha com toque no ombro.",
            poseType = ExercisePoseType.PLANK
        )
    )

    fun exercisesForMode(mode: HomeWorkoutMode): List<HomeExercise> {
        val keys = when (mode) {
            HomeWorkoutMode.QUEIMA -> listOf(
                "polichinelo",
                "agachamento_livre",
                "mountain_climber",
                "afundo",
                "burpee",
                "abdominal_reto"
            )
            HomeWorkoutMode.PEITO_OMBROS -> listOf(
                "flexao_inclinada",
                "flexao_normal",
                "flexao_pike",
                "flexao_diamante",
                "prancha_toque_ombro"
            )
            HomeWorkoutMode.ABDOMEN -> listOf(
                "abdominal_reto",
                "abdominal_infra",
                "prancha",
                "mountain_climber",
                "prancha_toque_ombro"
            )
        }
        return keys.mapNotNull { key -> allExercises.find { it.key == key } }
    }

    val trackableMaxRepExercises: List<HomeExercise> = listOf(
        allExercises.first { it.key == "flexao_normal" },
        allExercises.first { it.key == "flexao_pike" },
        allExercises.first { it.key == "flexao_diamante" },
        allExercises.first { it.key == "abdominal_reto" },
        allExercises.first { it.key == "agachamento_livre" },
        allExercises.first { it.key == "burpee" }
    )
}

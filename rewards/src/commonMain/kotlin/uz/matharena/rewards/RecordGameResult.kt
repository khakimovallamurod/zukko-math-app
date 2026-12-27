package uz.matharena.rewards

import uz.matharena.core.practice.PracticeRecord
import uz.matharena.core.practice.PracticeRepository

/** O'yin natijasini rivoj qoidalari bilan birga saqlaydi. */
class RecordGameResult(private val repository: PracticeRepository) {
    suspend operator fun invoke(record: PracticeRecord, game: GameSummary): ProgressionResult {
        val result = Progression.apply(repository.loadProgress(), game, record.dayTashkent)
        repository.saveResult(record, result.progress, result.bonusXp, result.bonusCoins)
        return result
    }
}

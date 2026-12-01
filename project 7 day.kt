class Player(money: Int = 100, energy: Int = 10, ready: Int = 0) {
    var money: Int = money
        private set
    var energy: Int = energy
        private set
    var ready: Int = ready
        private set
    fun changeMoney(amount: Int) {
        money += amount
    }
    fun changeEnergy(ener: Int){
        energy+=ener
        energy = energy.coerceAtMost(10)
    }
    fun changeReady(read: Int){
        ready +=read
    }
}
abstract class Event(val name: String){
    abstract fun apply(player: Player)
}
class MoneyPlus(name: String, val mon: Int): Event(name){
    override fun apply(player: Player){
        player.changeMoney(mon)
    }
}
class FixedEvent(name: String, val bonus: Int): Event(name){
    override fun apply(player: Player){
        player.changeReady(bonus)
    }
}
class ConditionalEvent(name:String) : Event(name){
    override fun apply(player: Player) {
        if (player.energy>4){
            player.changeReady(8)
        }
        else {
            player.changeReady(2)
        }
    }
}
fun choose(player: Player, day: Int, events: List<Event>) {
    while (true) {
        print("Ваш выбор: ")
        val action = (readln().trim())
        when (action) {
            "1" -> {
                if (player.energy < 2) {
                    println("Не хватает энергии. Выбери другое действие.")
                    continue
                }
                player.changeReady(15)
                player.changeEnergy(-2)
                }
            "2" -> {
                if (player.money < 25) {
                    println("Для покупки нужно 25 бюджета. Выбери другое действие.")
                    continue
                }
                player.changeReady(20)
                player.changeMoney(-25)
            }
            "3" -> {
                if (day == 4 && player.money < 20) {
                    println("На прогулку нужно 20 бюджета. Выбери другое действие.")
                    continue
                }
                if (day == 4) {
                    player.changeMoney(-20)
                    player.changeEnergy(4)
                } else {
                    player.changeEnergy(2)
                }
            }
            else -> {
                println("Введите 1, 2 или 3.")
                continue}
        }
        val event = when {
            day == 1 && action == "1" -> events[0]
            day == 3 && action == "1" -> events[1]
            day == 1 && action == "2" -> events[2]
            day == 2 && action == "2" -> events[3]
            day == 6 && action == "2" -> events[4]
            day == 3 && action == "3" -> events[5]
            day == 5 -> events[6]
            else -> events[7]
        }

        println(event.name)
        event.apply(player)
        return
    }
}
data class DayRecorder(val day: Int, val moneyChange: Int, val energyChange: Int, val readyChange: Int, val comment: String? = null){

}

fun main(){
    val player = Player()
    val history = mutableListOf<DayRecorder>()
    val events = listOf<Event>(
        FixedEvent("Сосед помог нарубить дрова", 5),
        FixedEvent("Лесник подарил запасной веник", 5),
        MoneyPlus("Дрова оказались со скидкой", 10),
        FixedEvent("Уборщица плохо убралась", -5),
        MoneyPlus("В магазине сделали скидку на закуски", 5),
        MoneyPlus("Наушники сломались. Пришлось купить новые", -15),
        ConditionalEvent("Пробная топка"),
        FixedEvent("Друг привёз запасное полотенце", 1)
    )
    val text = listOf("День 1. До бани ещё целая неделя, но ничего не готово!\n" +
            "1. Нарубить дрова для печи\n" +
            "2. Купить хорошие берёзовые дрова\n" +
            "3. Полежать на диване и морально подготовиться",
        "День 2. Баня заросла паутиной. Пора наводить порядок!\n" +
                "1. Самостоятельно отмыть баню\n" +
                "2. Нанять уборщика\n" +
                "3. Отдохнуть, ведь грязь никуда не убежит",
        "День 3. Без веников какая баня? Нужно срочно что-то придумать!\n" +
                "1. Отправиться в лес за берёзовыми ветками\n" +
                "2. Купить готовые банные веники\n" +
                "3. Поспать и восстановить силы",
        "День 4. Друзья уже спрашивают, когда будем париться!\n" +
                "1. Самостоятельно подготовить раздевалку и комнату отдыха\n" +
                "2. Купить полотенца, тапочки и банные принадлежности\n" +
                "3. Cводить жену погулять",
        "День 5. До похода осталось совсем немного, а печь барахлит!\n" +
                "1. Самостоятельно почистить печь и проверить тягу\n" +
                "2. Вызвать мастера для обслуживания печи\n" +
                "3. Восстановить энергию и отложить дела",
        "День 6. Завтра баня! Друзья требуют идеального вечера!\n" +
                "1. Подготовить стол, посуду и комнату отдыха\n" +
                "2. Купить закуски и напитки\n" +
                "3. Выспаться перед большим днём",
        "День 7. Последний шанс! Друзья уже собираются!\n" +
                "1. Провести генеральную подготовку бани\n" +
                "2. Заказать срочную помощь с подготовкой\n" +
                "3. Отдохнуть и надеяться, что всё получится")
    var nowDay = 1
    println("Добро пожаловать в игру '7 дней до похода в баню'")
    println("У вас есть ${player.money} единиц бюджета, ${player.energy} энергии и ${player.ready} " +
            "очков готовности. Для успешного похода в баню с друзьями необходимо набрать не менее 100 очков готовности")

    while (nowDay <= text.size && player.energy>0 && player.ready < 100 && player.money >0) {
        println("Сегодня ${nowDay} день подготовки. Баланс: ${player.money} бюджета, ${player.energy} энергии, ${player.ready} готовности")
        println(text[nowDay-1])
        val moneyBefore = player.money
        val energyBefore = player.energy
        val readyBefore = player.ready
        choose(player, nowDay, events)
        history.add(
            DayRecorder(
                day = nowDay,
                moneyChange = player.money - moneyBefore,
                energyChange = player.energy - energyBefore,
                readyChange = player.ready - readyBefore,
                comment = if (nowDay == 5) "Провели пробную топку" else null
            )
        )
        nowDay += 1
        println("\n")
    }
    println("История прохождения")

    for (record in history) {
        println(
            "День ${record.day} — бюджет ${record.moneyChange}, " +
                    "энергия ${record.energyChange}, готовность ${record.readyChange}"
        )
        if (record.comment != null) {
            println("  Комментарий — ${record.comment}")
        }
    }
    val rankedDays = history.sortedByDescending { it.readyChange }
    val bestDay = rankedDays.firstOrNull()
    val worstDay = rankedDays.lastOrNull()

    if (bestDay != null && worstDay != null) {
        println("Лучший день — ${bestDay.day}, прирост ${bestDay.readyChange}")
        println("Худший день — ${worstDay.day}, прирост ${worstDay.readyChange}")
    }
    val moneySpent = history.filter { it.moneyChange < 0 }.sumOf { -it.moneyChange }
    val energySpent = history.filter { it.energyChange < 0 }.sumOf { -it.energyChange }
    println("Расход бюджета с учётом событий дня — $moneySpent")
    println("Расход энергии с учётом событий дня — $energySpent")

    when {
        player.energy <= 0 -> println("Вы проиграли, силы закончились")
        player.money <= 0 -> println("Вы проиграли, бюджет закончился")
        player.ready >= 100 -> println("Вы победили, молодцы")
        else -> println("Вы проиграли, время вышло")
    }
}
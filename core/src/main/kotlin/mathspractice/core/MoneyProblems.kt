package mathspractice.core

import kotlin.random.Random

/** An answer with the two steps that lead to it. */
data class Worked(val answer: Int, val working: String)

/** The sums behind the money problems, kept apart from the wording so they are easy to test. */
object MoneySums {
    fun sameItemsChange(paid: Int, count: Int, price: Int): Worked {
        val cost = count * price
        return Worked(paid - cost, "$count × $price = $cost, then $paid − $cost = ${paid - cost}")
    }

    fun twoItemsChange(paid: Int, first: Int, second: Int): Worked {
        val cost = first + second
        return Worked(paid - cost, "$first + $second = $cost, then $paid − $cost = ${paid - cost}")
    }

    fun moreAfterSaving(price: Int, perDay: Int, days: Int): Worked {
        val saved = perDay * days
        return Worked(price - saved, "$perDay × $days = $saved, then $price − $saved = ${price - saved}")
    }

    fun moreForItems(count: Int, price: Int, has: Int): Worked {
        val cost = count * price
        return Worked(cost - has, "$count × $price = $cost, then $cost − $has = ${cost - has}")
    }

    fun moreAfterGift(price: Int, has: Int, gift: Int): Worked {
        val total = has + gift
        return Worked(price - total, "$has + $gift = $total, then $price − $total = ${price - total}")
    }

    fun findOneThenMany(firstCount: Int, firstCost: Int, secondCount: Int): Worked {
        val one = firstCost / firstCount
        return Worked(
            one * secondCount,
            "$firstCost ÷ $firstCount = $one, then $one × $secondCount = ${one * secondCount}",
        )
    }

    fun workBack(paid: Int, count: Int, change: Int): Worked {
        val cost = paid - change
        return Worked(cost / count, "$paid − $change = $cost, then $cost ÷ $count = ${cost / count}")
    }

    fun percentOff(price: Int, percent: Int): Worked {
        val divisor = 100 / percent
        val off = price / divisor
        return Worked(price - off, "$price ÷ $divisor = $off, then $price − $off = ${price - off}")
    }

    fun halfPriceChange(price: Int, paid: Int): Worked {
        val cost = price / 2
        return Worked(paid - cost, "$price ÷ 2 = $cost, then $paid − $cost = ${paid - cost}")
    }
}

/** Two-step shopping problems. The rules are in docs/level-2-money-word-problems.md. */
internal object MoneyProblems {
    private class Item(val one: String, val many: String, val prices: IntRange) {
        val withArticle = (if (one.first() in "aeiou") "an " else "a ") + one
    }

    private val smallItems = listOf(
        Item("apple", "apples", 15..80),
        Item("banana", "bananas", 5..15),
        Item("orange", "oranges", 10..30),
        Item("mango", "mangoes", 20..80),
        Item("pencil", "pencils", 5..20),
        Item("eraser", "erasers", 5..15),
        Item("notebook", "notebooks", 20..60),
        Item("sticker", "stickers", 5..30),
        Item("balloon", "balloons", 5..20),
        Item("candle", "candles", 5..25),
        Item("bun", "buns", 10..30),
        Item("pen", "pens", 10..40),
    )

    private val bigItems = listOf(
        Item("ball", "balls", 50..150),
        Item("skipping rope", "skipping ropes", 50..150),
        Item("toy car", "toy cars", 100..300),
        Item("kite", "kites", 80..200),
        Item("book", "books", 100..300),
        Item("cap", "caps", 80..240),
        Item("puzzle", "puzzles", 120..400),
        Item("bag", "bags", 200..480),
        Item("game", "games", 200..480),
    )

    private val counts = listOf(2, 3, 4, 5, 10)
    private val notes = listOf(50, 100, 200, 500)
    private const val SAVING_STEP = 5

    fun generate(type: ProblemType, random: Random, name: String): Problem {
        val (question, worked) = when (type) {
            ProblemType.MONEY_SAME_ITEMS -> sameItems(random, name)
            ProblemType.MONEY_TWO_ITEMS -> twoItems(random, name)
            ProblemType.MONEY_HOW_MUCH_MORE -> howMuchMore(random, name)
            ProblemType.MONEY_FIND_ONE -> findOne(random)
            ProblemType.MONEY_WORK_BACK -> workBack(random, name)
            ProblemType.MONEY_PERCENT_OFF -> percentOff(random, name)
            else -> error("$type is not a money problem")
        }
        return Problem(type, question, worked.answer, worked.working)
    }

    private fun sameItems(random: Random, name: String): Pair<String, Worked> {
        val (item, count, price) = affordable(random)
        val paid = noteAbove(count * price, random)
        val buys = "$count ${item.many} for $price rs each"
        val question = if (random.nextBoolean()) {
            "$name goes to the store with $paid rs and buys $buys. How much money does $name get back?"
        } else {
            "$name pays with a $paid rs note for $buys. How much change does $name get?"
        }
        return question to MoneySums.sameItemsChange(paid, count, price)
    }

    private fun twoItems(random: Random, name: String): Pair<String, Worked> {
        val (first, second) = (smallItems + bigItems.filter { it.prices.last <= 240 }).shuffled(random)
        val a = price(first, random)
        val b = price(second, random)
        val paid = noteAbove(a + b, random)
        val buys = "${first.withArticle} for $a rs and ${second.withArticle} for $b rs"
        return "$name has $paid rs and buys $buys. How much money is left?" to
            MoneySums.twoItemsChange(paid, a, b)
    }

    private fun howMuchMore(random: Random, name: String): Pair<String, Worked> = when (random.nextInt(3)) {
        0 -> {
            val item = bigItems.random(random)
            val price = price(item, random)
            val days = counts.filter { SAVING_STEP * it < price }.random(random)
            val perDay = dailySaving(price, days, random)
            "${item.withArticle.capitalised()} costs $price rs. $name saves $perDay rs a day for $days days. " +
                "How much more money does $name need?" to MoneySums.moreAfterSaving(price, perDay, days)
        }
        1 -> {
            val (item, count, price) = affordable(random)
            val has = roundAmountBelow(count * price, random)
            "$name wants $count ${item.many} for $price rs each and has $has rs. " +
                "How much more money does $name need?" to MoneySums.moreForItems(count, price, has)
        }
        else -> {
            val item = bigItems.random(random)
            val price = price(item, random)
            val has = 10 * random.nextInt(1, price / 20 + 1)
            val gift = roundAmountBelow(price - has, random)
            val giver = listOf("an aunt", "an uncle", "a grandparent", "a cousin").random(random)
            "${item.withArticle.capitalised()} costs $price rs. $name has $has rs and gets $gift rs from $giver. " +
                "How much more money does $name need?" to MoneySums.moreAfterGift(price, has, gift)
        }
    }

    private fun findOne(random: Random): Pair<String, Worked> {
        val item = smallItems.filter { it.prices.last <= 30 }.random(random)
        val one = random.nextInt(item.prices.first, item.prices.last + 1)
        val (first, second) = counts.shuffled(random)
        val cost = one * first
        return "$first ${item.many} cost $cost rs. How much do $second ${item.many} cost?" to
            MoneySums.findOneThenMany(first, cost, second)
    }

    private fun workBack(random: Random, name: String): Pair<String, Worked> {
        val (item, count, price) = affordable(random)
        val paid = noteAbove(count * price, random)
        val change = paid - count * price
        return "$name pays $paid rs for $count ${item.many} and gets $change rs back. " +
            "How much does one ${item.one} cost?" to MoneySums.workBack(paid, count, change)
    }

    private fun percentOff(random: Random, name: String): Pair<String, Worked> {
        val item = bigItems.random(random)
        val percent = listOf(10, 25, 50).random(random)
        // Multiples of 20 divide exactly by 10, 4 and 2.
        val price = 20 * random.nextInt((item.prices.first + 19) / 20, item.prices.last / 20 + 1)
        val offer = "${item.withArticle.capitalised()} costs $price rs. The store takes $percent% off."
        if (percent != 50) {
            return "$offer How much does $name pay?" to MoneySums.percentOff(price, percent)
        }
        val paid = noteAbove(price / 2, random)
        return "$offer $name pays with a $paid rs note. How much change does $name get?" to
            MoneySums.halfPriceChange(price, paid)
    }

    /** An item, how many, and a price, costing less than the largest note in total. */
    private fun affordable(random: Random): Triple<Item, Int, Int> {
        while (true) {
            val item = smallItems.random(random)
            val count = counts.random(random)
            val price = price(item, random)
            if (count * price < notes.last()) return Triple(item, count, price)
        }
    }

    /** Prices above 20 rs end in 0 or 5, so the sums stay friendly. */
    private fun price(item: Item, random: Random): Int {
        val price = random.nextInt(item.prices.first, item.prices.last + 1)
        return if (price > 20) price / 5 * 5 else price
    }

    /** One of the two smallest notes worth more than [cost]. */
    private fun noteAbove(cost: Int, random: Random): Int = notes.filter { it > cost }.take(2).random(random)

    private fun roundAmountBelow(limit: Int, random: Random): Int {
        val tens = (limit - 1) / 10
        return if (tens >= 1) 10 * random.nextInt(1, tens + 1) else random.nextInt(1, limit)
    }

    /** Daily savings in 5s, so that the savings over all [days] stay below [price]. */
    private fun dailySaving(price: Int, days: Int, random: Random): Int =
        SAVING_STEP * random.nextInt(1, (price - 1) / (SAVING_STEP * days) + 1)

    private fun String.capitalised() = replaceFirstChar { it.uppercase() }
}

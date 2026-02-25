import Types.{Bit, Digit, Even, NoParity, Odd, One, Parity, Pixel, Str, Zero}

import java.awt.image.ComponentColorModel
import scala.collection.immutable

object Decoder {
  // TODO 1.1
  def toBit(s: Char): Bit = {
    s match {
      case '0' => Zero
      case '1' => One
    }
  }
  def toBit(s: Int): Bit = {
    s match {
      case 0 => Zero
      case 1 => One
    }
  }

  // TODO 1.2
  def complement(c: Bit): Bit = {
    c match {
      case Zero => One
      case One => Zero
    }
  }

  // TODO 1.3
  val LStrings: List[String] = List("0001101", "0011001", "0010011", "0111101", "0100011",
    "0110001", "0101111", "0111011", "0110111", "0001011")
  val leftOddList: List[List[Bit]] = LStrings.map(_.map(toBit).toList) // codificări L
  val rightList: List[List[Bit]] = leftOddList.map(_.map(complement).toList) // codificări R
  val leftEvenList: List[List[Bit]] = rightList.map(_.reverse.toList) // codificări  G

  // TODO 1.4
  def group[A](l: List[A]): List[List[A]] = {
    def loop(remain: List[A], current_group: List[A], acc: List[List[A]]): List[List[A]] = {
      remain match {
        case Nil =>
          if (current_group.isEmpty) acc
          else acc :+ current_group
        case x :: xs =>
          if (current_group.isEmpty || x == current_group.head) {
            loop(xs, current_group :+ x, acc)
          } else {
            loop(xs, List(x), acc :+ current_group)
          }
      }
    }
    loop(l, List(), List())
  }

  // TODO 1.5
  def runLength[A](l: List[A]): List[(Int, A)] = {
    group(l).map(x => (x.size, x.head))
  }

  case class RatioInt(n: Int, d: Int) extends Ordered[RatioInt] {
    require(d != 0, "Denominator cannot be zero")
    private val gcd = BigInt(n).gcd(BigInt(d)).toInt
    val a = n / gcd // numărător
    val b = d / gcd // numitor

    override def toString: String = s"$a/$b"

    override def equals(obj: Any): Boolean = obj match {
      case that: RatioInt => this.a.abs == that.a.abs &&
        this.b.abs == that.b.abs &&
        this.a.sign * this.b.sign == that.a.sign * that.b.sign
      case _ => false
    }

    // TODO 2.1
    def -(other: RatioInt): RatioInt = {
      val numarator = this.a * other.b - this.b * other.a
      val numitor = this.b * other.b
      val GCD = BigInt(numarator).gcd(BigInt(numitor)).toInt
      RatioInt(numarator / GCD, numitor / GCD)
    }
    def +(other: RatioInt): RatioInt = {
      val numarator = this.a * other.b + this.b * other.a
      val numitor = this.b * other.b
      val GCD = BigInt(numarator).gcd(BigInt(numitor)).toInt
      RatioInt(numarator / GCD, numitor / GCD)
    }
    def *(other: RatioInt): RatioInt = {
      val numarator = this.a * other.a
      val numitor = this.b * other.b
      val GCD = BigInt(numarator).gcd(BigInt(numitor)).toInt
      RatioInt(numarator / GCD, numitor / GCD)
    }
    def /(other: RatioInt): RatioInt = {
      val numarator = this.a * other.b
      val numitor = this.b * other.a
      val GCD = BigInt(numarator).gcd(BigInt(numitor)).toInt
      RatioInt(numarator / GCD, numitor / GCD)
    }

    // TODO 2.2
    def compare(other: RatioInt): Int = {
      val thisNumarator = this.a * other.b
      val otherNumarator = this.b * other.a
      if (thisNumarator > otherNumarator) 1
      else if (thisNumarator < otherNumarator) -1
      else 0
    }
  }

  // TODO 3.1
  def scaleToOne[A](l: List[(Int, A)]): List[(RatioInt, A)] = {
    val nr_elem = l.map(_._1).sum
    l.map {
      case (k, elem) =>
        val ratio = RatioInt(k, nr_elem)
        (ratio, elem)
    }
  }

  // TODO 3.2
  def scaledRunLength(l: List[(Int, Bit)]): (Bit, List[RatioInt]) = {
    val nr_elem = l.map(_._1).sum
    val first = l.head._2
    val list =
      l.map {
        case (k, _) =>
          RatioInt(k, nr_elem)
      }
    (first, list)
  }

  // TODO 3.3
  def toParities(s: Str): List[Parity] = {
    s.map {
      case 'L' => Odd
      case 'G' => Even
    }
  }

  // TODO 3.4
  val PStrings: List[String] = List("LLLLLL", "LLGLGG", "LLGGLG", "LLGGGL", "LGLLGG",
    "LGGLLG", "LGGGLL", "LGLGLG", "LGLGGL", "LGGLGL")
  val leftParityList: List[List[Parity]] = PStrings.map(_.toList).map(toParities)

  // TODO 3.5
  type SRL = (Bit, List[RatioInt])
  val leftOddSRL:  List[SRL] = leftOddList.map(runLength(_)).map(scaledRunLength)
  val leftEvenSRL:  List[SRL] = leftEvenList.map(runLength(_)).map(scaledRunLength)
  val rightSRL:  List[SRL] = rightList.map(runLength(_)).map(scaledRunLength)

  // TODO 4.1
  def distance(l1: SRL, l2: SRL): RatioInt = {
    val (bit1, list1) = l1;
    val (bit2, list2) = l2;

    if (bit1 != bit2) return RatioInt(100, 1)

    val dif = list1.zip(list2).map {
      case (ratio1, ratio2) => {
        val ratio = ratio1 - ratio2
        if (ratio.a < 0) ratio * RatioInt(-1, 1)
        else ratio
      }
    }
    dif.foldLeft(RatioInt(0, 1))(_ + _)
  }

  // TODO 4.2
  def bestMatch(SRL_Codes: List[SRL], digitCode: SRL): (RatioInt, Digit) = {
    val SRL_Index = SRL_Codes.zipWithIndex
    val distances = SRL_Index.map {
      case (code, index) =>
        (distance(code, digitCode), index)
    }
    distances.min
  }

  // TODO 4.3
  def bestLeft(digitCode: SRL): (Parity, Digit) = {
    val (odd_dist, odd_digit) = bestMatch(leftOddSRL, digitCode)
    val (even_dist, even_digit) = bestMatch(leftEvenSRL, digitCode)

    if (odd_dist < even_dist) (Odd, odd_digit)
    else (Even, even_digit)
  }

  // TODO 4.4
  def bestRight(digitCode: SRL): (Parity, Digit) = {
    val (dist, digit) = bestMatch(rightSRL, digitCode)
    (NoParity, digit)
  }

  def chunkWith[A](f: List[A] => (List[A], List[A]))(l: List[A]): List[List[A]] = {
    l match {
      case Nil => Nil
      case _ =>
        val (h, t) = f(l)
        h :: chunkWith(f)(t)
    }
  }

  def chunksOf[A](n: Int)(l: List[A]): List[List[A]] =
    chunkWith((l: List[A]) => l.splitAt(n))(l)

  // TODO 4.5
  def findLast12Digits(rle:  List[(Int, Bit)]): List[(Parity, Digit)] = {
    val leftGroup = rle.drop(3).take(24)
    val rightGroup = rle.drop(32).take(24)

    val leftChunks = chunksOf(4)(leftGroup)
    val rightChunks = chunksOf(4)(rightGroup)

    val leftDigits = leftChunks.map(scaledRunLength).map(bestLeft)
    val rightDigits = rightChunks.map(scaledRunLength).map(bestRight)

    leftDigits ++ rightDigits
  }

  // TODO 4.6
  def firstDigit(l: List[(Parity, Digit)]): Option[Digit] = {
    val parities = l.take(6).map(_._1)
    def search(index: Int, parityList: List[List[Parity]]): Option[Digit] = {
      if (!parityList.isEmpty) {
        if (parityList.head == parities) Some(index)
        else search(index + 1, parityList.tail)
      }
      else {
        None
      }
    }
    search(0, leftParityList)
  }

  // TODO 4.7
  def checkDigit(l: List[Digit]): Digit = {
    val wi = List(1, 3, 1, 3, 1, 3, 1, 3, 1, 3, 1, 3)
    val s = l.zip(wi).map {
      case (ci, wi) => ci * wi
    }.sum
    (10 - (s % 10)) % 10
  }

  
  // TODO 4.8
  def verifyCode(code: List[(Parity, Digit)]): Option[String] = {
    if (code.length == 13) {
      val first = code(0)._2
      val first_func = firstDigit(code.drop(1)).getOrElse(0)
      if (first.equals(first_func)) {
        val last = code(12)._2
        val last_func = checkDigit(code.map(_._2))
        if (last == last_func) {
          Some(code.map(_._2).foldLeft("")(_ + _))
        }
        else {
          None
        }
      }
      else {
        None
      }
    }
    else {
      None
    }
  }

  // TODO 4.9
  def solve(rle:  List[(Int, Bit)]): Option[String] = {
    val list = findLast12Digits(rle)
    val first = firstDigit(list).getOrElse(0)
    verifyCode((NoParity, first) :: list)

  }
  
  def checkRow(row: List[Pixel]): List[List[(Int, Bit)]] = {
    val rle = runLength(row);

    def condition(sl: List[(Int, Pixel)]): Boolean = {
      if (sl.isEmpty) false
      else if (sl.size < 59) false
      else sl.head._2 == 1 &&
        sl.head._1 == sl.drop(2).head._1 &&
        sl.drop(56).head._1 == sl.drop(58).head._1
    }

    rle.sliding(59, 1)
      .filter(condition)
      .toList
      .map(_.map(pair => (pair._1, toBit(pair._2))))
  }
}



package com.id365.nfcsandbox.nfc.domainParameters

import androidx.compose.ui.text.toLowerCase
import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.toHexArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.math.BigInteger
import kotlin.random.Random

internal class PointTest {

    @Test
    fun testConstructors() {
        val curve = BrainpoolP256r1()
        // Using BigIntegers directly
        val bi = Point(curve,
            BigInteger(1, "824FBA91C9CBE26BEF53A0EBE7342A3BF178CEA9F45DE0B70AA601651FBA3F57".toHexArray()),
            BigInteger(1, "30D8C879AAA9C9F73991E61B58F4D52EB87A0A0C709A49DC63719363CCD13C54".toHexArray())
        )
        // Using ByteArrays
        val ba = Point(curve,
            "824FBA91C9CBE26BEF53A0EBE7342A3BF178CEA9F45DE0B70AA601651FBA3F57".toHexArray(),
            "30D8C879AAA9C9F73991E61B58F4D52EB87A0A0C709A49DC63719363CCD13C54".toHexArray()
        )
        // Using strings
        val strings = Point(curve,
            "824FBA91C9CBE26BEF53A0EBE7342A3BF178CEA9F45DE0B70AA601651FBA3F57",
            "30D8C879AAA9C9F73991E61B58F4D52EB87A0A0C709A49DC63719363CCD13C54"
        )
        val fromLists = Point(curve,
            "824FBA91C9CBE26BEF53A0EBE7342A3BF178CEA9F45DE0B70AA601651FBA3F57".toHexArray().toList(),
            "30D8C879AAA9C9F73991E61B58F4D52EB87A0A0C709A49DC63719363CCD13C54".toHexArray().toList()
        )

        assertEquals(bi, ba)
        assertEquals(bi, strings)
        assertEquals(bi, fromLists)
    }

    @Test
    fun plusYieldsNewPoint() {
        val curve = BrainpoolP256r1()
        val point = Point(curve)

        val newPoint = point + point
        assertNotEquals(point.x, newPoint.x)
        assertNotEquals(point.y, newPoint.y)

        assertEquals(BigInteger("52575969560191351534542091466380106041028581718640875237441073011616025668110"), newPoint.x)
        assertEquals(BigInteger("24843789797109572893402439557748964186754677981311543350228155441542769376468"), newPoint.y)
    }

    @Test
    fun plusInfPlusInfGivesInf() {
        val curve = BrainpoolP256r1()
        val inf = Inf(curve)

        val newPoint = inf + inf
        assertEquals(inf, newPoint)
    }

    @Test
    fun plusInfPlusPointGivesPoint() {
        val curve = BrainpoolP256r1()
        val inf = Inf(curve)
        val point = Point(curve)

        val newPoint = inf + point
        assertEquals(point, newPoint)
    }

    @Test
    fun plusPointPlusInfGivesPoint() {
        val curve = BrainpoolP256r1()
        val inf = Inf(curve)
        val point = Point(curve)

        val newPoint = point + inf
        assertEquals(point, newPoint)
    }

    @Test
    fun times() {
        val curve = BrainpoolP256r1()
        val point = Point(curve, curve.spec.generator.affineX, curve.spec.generator.affineY)

        val privateKey = BigInteger(1, "7F4EF07B9EA82FD78AD689B38D0BC78CF21F249D953BC46F4C6E19259C010F99".toHexArray())

        val newPoint = point * privateKey

        val expectedX = "7ACF3EFC982EC45565A4B155129EFBC74650DCBFA6362D896FC70262E0C2CC5E"
        val expectedY = "544552DCB6725218799115B55C9BAA6D9F6BC3A9618E70C25AF71777A9C4922D"
        val actualX = newPoint.x.toByteArray().formatString
        val actualY = newPoint.y.toByteArray().formatString
        assertEquals(expectedX, actualX)
        assertEquals(expectedY, actualY)
    }

    @Test
    fun timesMultiplyWithSecretGivesShared() {
        val curve = BrainpoolP256r1()
        val point = Point(curve,
            BigInteger(1, "824FBA91C9CBE26BEF53A0EBE7342A3BF178CEA9F45DE0B70AA601651FBA3F57".toHexArray()),
            BigInteger(1, "30D8C879AAA9C9F73991E61B58F4D52EB87A0A0C709A49DC63719363CCD13C54".toHexArray())
        )
        val privateKey = BigInteger(1, "7F4EF07B9EA82FD78AD689B38D0BC78CF21F249D953BC46F4C6E19259C010F99".toHexArray())

        val sharedSecret = point * privateKey

        val expectedResult = Point(curve,
            BigInteger("60332EF2450B5D247EF6D3868397D398852ED6E8CAF6FFEEF6BF85CA57057FD5".toHexArray()),
            BigInteger("0840CA7415BAF3E43BD414D35AA4608B93A2CAF3A4E3EA4E82C9C13D03EB7181".toHexArray())
        )

        assertEquals(expectedResult, sharedSecret)
    }

    @Test
    fun timesMultiplyWithSecretGivesOtherShared() {
        val curve = BrainpoolP256r1()
        val point = Point(curve,
            BigInteger(1, "9E880F842905B8B3181F7AF7CAA9F0EFB743847F44A306D2D28C1D9EC65DF6DB".toHexArray()),
            BigInteger(1, "7764B22277A2EDDC3C265A9F018F9CB852E111B768B326904B59A0193776F094".toHexArray()),
        )
        val privateKey = BigInteger(1, "A73FB703AC1436A18E0CFA5ABB3F7BEC7A070E7A6788486BEE230C4A22762595".toHexArray())

        val sharedSecret = (point * privateKey).x.toByteArray().formatString

        val expectedResult = "28768D20701247DAE81804C9E780EDE582A9996DB4A315020B2733197DB84925"

        assertEquals(expectedResult, sharedSecret)
    }

    @Test
    fun timesGivenNonceAndSharedGivesMappedGenerator() {
        val curve = BrainpoolP256r1()
        val expectedResult = Point(curve,
            "8CED63C91426D4F0EB1435E7CB1D74A46723A0AF21C89634F65A9AE87A9265E2",
            "8C879506743F8611AC33645C5B985C80B5F09A0B83407C1B6A4D857AE76FE522"
        )
        val sharedSecret = Point(curve,
            "60332EF2450B5D247EF6D3868397D398852ED6E8CAF6FFEEF6BF85CA57057FD5",
            "0840CA7415BAF3E43BD414D35AA4608B93A2CAF3A4E3EA4E82C9C13D03EB7181"
        )
        val nonce = BigInteger(1, "3F00C4D39D153F2B2A214A078D899B22".toHexArray())

        val mappedGenerator = curve.g * nonce + sharedSecret

        assertEquals(expectedResult, mappedGenerator)
    }

    @Test
    fun produceSharedSecretTwoWays() {
        val curve = BrainpoolP384r1()
        val nonce = Random.nextBytes(16)
        val icSK = Random.nextBytes(32)
        val ifdSK = Random.nextBytes(32)
        val icPK = curve.g * BigInteger(1, icSK)
        val ifdPK = curve.g * BigInteger(1, ifdSK)

        val sharedSecretA = icPK * BigInteger(1, ifdSK)
        val sharedSecretB = ifdPK * BigInteger(1, icSK)

        assertEquals(sharedSecretA, sharedSecretB)

        val generator = curve.g * BigInteger(1, nonce) + sharedSecretA
        val icESK = Random.nextBytes(32)
        val ifdESK = Random.nextBytes(32)

        val icEPK = generator * BigInteger(1, icESK)
        val ifdEPK = generator * BigInteger(1, ifdESK)

        val eSharedSecretA = icEPK * BigInteger(1, ifdESK)
        val eSharedSecretB = ifdEPK * BigInteger(1, icESK)

        assertEquals(eSharedSecretA, eSharedSecretB)
    }

    @Test
    fun BigIntegerPaddingTest() {
        val ox = "9e880f842905b8b3181f7af7caa9f0efb743847f44a306d2d28c1d9ec65df6db"
        val oy = "7764b22277a2eddc3c265a9f018f9cb852e111b768b326904b59a0193776f094"
        val x = BigInteger(1, ox.toHexArray())
        val y = BigInteger(1, oy.toHexArray())
        val sx = x.toByteArray().dropWhile { it == 0.toByte() }.formatString.toLowerCase()
        val sy = y.toByteArray().dropWhile { it == 0.toByte() }.formatString.toLowerCase()

        assertEquals(ox, sx)
        assertEquals(oy, sy)
    }
}
package starknet.crypto

import com.swmansion.starknet.crypto.StarknetCurve
import com.swmansion.starknet.crypto.StarknetCurveSignature
import com.swmansion.starknet.data.types.Felt
import com.swmansion.starknet.extensions.toFelt
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import java.math.BigInteger

val PRIVATE_KEY = Felt.fromHex("0x4070e7abfa479cf8a30d38895e93800a88862c4a65aa00e2b11495998818046")
val PUBLIC_KEY = Felt.fromHex("0x7697f8f9a4c3e2b1efd882294462fda2ca9c439d02a3a04cf0a0cdb627f11ee")

internal class StarknetCurveTest {
    companion object {
        // Test vectors and private key reference: https://github.com/starkware-libs/starkex-resources/blob/844ac3dcb1f735451457f7eecc6e37cd96d1cb2d/crypto/starkware/crypto/signature/rfc6979_signature_test_vector.json#L1
        private val RFC6979_PRIVATE_KEY = Felt.fromHex("0x3c1e9550e66958296d11b60f8e8e7a7ad990d07fa65d5f7652c4a6c87d4e3cc")

        @JvmStatic
        private fun getRfc6979TestVectors(): List<Pair<Felt, StarknetCurveSignature>> =
            listOf(
                Pair(
                    Felt.fromHex("0x1"),
                    StarknetCurveSignature(
                        Felt(BigInteger("3162358736122783857144396205516927012128897537504463716197279730251407200037")),
                        Felt(BigInteger("1447067116407676619871126378936374427636662490882969509559888874644844560850")),
                    ),
                ),
                Pair(
                    Felt.fromHex("0x11"),
                    StarknetCurveSignature(
                        Felt(BigInteger("2282960348362869237018441985726545922711140064809058182483721438101695251648")),
                        Felt(BigInteger("2905868291002627709651322791912000820756370440695830310841564989426104902684")),
                    ),
                ),
                Pair(
                    Felt.fromHex("0x223"),
                    StarknetCurveSignature(
                        Felt(BigInteger("2851492577225522862152785068304516872062840835882746625971400995051610132955")),
                        Felt(BigInteger("2227464623243182122770469099770977514100002325017609907274766387592987135410")),
                    ),
                ),
                Pair(
                    Felt.fromHex("0x9999"),
                    StarknetCurveSignature(
                        Felt(BigInteger("3551214266795401081823453828727326248401688527835302880992409448142527576296")),
                        Felt(BigInteger("2580950807716503852408066180369610390914312729170066679103651110985466032285")),
                    ),
                ),
                Pair(
                    Felt.fromHex("0x387e76d1667c4454bfb835144120583af836f8e32a516765497d23eabe16b3f"),
                    StarknetCurveSignature(
                        Felt(BigInteger("3518448914047769356425227827389998721396724764083236823647519654917215164512")),
                        Felt(BigInteger("3042321032945513635364267149196358883053166552342928199041742035443537684462")),
                    ),
                ),
                Pair(
                    Felt.fromHex("0x3a7e76d1697c4455bfb835144120283af236f8e32a516765497d23eabe16b2"),
                    StarknetCurveSignature(
                        Felt(BigInteger("2261926635950780594216378185339927576862772034098248230433352748057295357217")),
                        Felt(BigInteger("2708700003762962638306717009307430364534544393269844487939098184375356178572")),
                    ),
                ),
                Pair(
                    Felt.fromHex("0xfa5f0cd1ebff93c9e6474379a213ba111f9e42f2f1cb361b0327e0737203"),
                    StarknetCurveSignature(
                        Felt(BigInteger("3016953906936760149710218073693613509330129567629289734816320774638425763370")),
                        Felt(BigInteger("306146275372136078470081798635201810092238376869367156373203048583896337506")),
                    ),
                ),
                Pair(
                    Felt.fromHex("0x4c1e9550e66958296d11b60f8e8e7f7ae99dd0cfa6bd5fa652c1a6c87d4e2cc"),
                    StarknetCurveSignature(
                        Felt(BigInteger("3562728603055564208884290243634917206833465920158600288670177317979301056463")),
                        Felt(BigInteger("1958799632261808501999574190111106370256896588537275453140683641951899459876")),
                    ),
                ),
                Pair(
                    Felt.fromHex("0x6362b40c218fb4c8a8bd42ca482145e8513b78e00faa0de76a98ba14fc37ae8"),
                    StarknetCurveSignature(
                        Felt(BigInteger("3485557127492692423490706790022678621438670833185864153640824729109010175518")),
                        Felt(BigInteger("897592218067946175671768586886915961592526001156186496738437723857225288280")),
                    ),
                ),
            )
    }

    @Test
    fun `signing with K`() {
        val hash = Felt.fromHex("0x052fc40e34aee86948cd47e1a0096fa67df8410f81421f314a1eb18102251a82")
        val signature =
            StarknetCurve.sign(
                privateKey = PRIVATE_KEY,
                hash = hash,
                k = Felt.fromHex("0x6d45bce40ffc4a8cd4cb656048d023a90913e70e589362b41e4334c721cec4b").value,
            )

        // Verified it is a correct signature using cairo-lang package
        val r = Felt.fromHex("0x76a835cfbccd598b9429f6fce09acace91001abcfa68c36022e42dbdb024385")
        val s = Felt.fromHex("0x198ef0ca145ad0fbd175426788d9a7c84de3764f51bfc0fe0579caca660bfe4")
        assertEquals(
            StarknetCurveSignature(r, s),
            signature,
        )

        assertTrue(
            StarknetCurve.verify(
                publicKey = PUBLIC_KEY,
                hash = hash,
                r = signature.r,
                s = signature.s,
            ),
        )
    }

    @Test
    fun `signing without K`() {
        val hash = Felt.fromHex("0x052fc40e34aee86948cd47e1a0096fa67df8410f81421f314a1eb18102251a82")
        val signature =
            StarknetCurve.sign(
                privateKey = PRIVATE_KEY,
                hash = hash,
            )

        // Verified it is a correct signature using cairo-lang package
        val r = Felt.fromHex("0x76a835cfbccd598b9429f6fce09acace91001abcfa68c36022e42dbdb024385")
        val s = Felt.fromHex("0x198ef0ca145ad0fbd175426788d9a7c84de3764f51bfc0fe0579caca660bfe4")
        assertEquals(
            StarknetCurveSignature(r, s),
            signature,
        )

        assertTrue(
            StarknetCurve.verify(
                publicKey = PUBLIC_KEY,
                hash = hash,
                r = signature.r,
                s = signature.s,
            ),
        )
    }

    @ParameterizedTest
    @MethodSource("getRfc6979TestVectors")
    fun `signing matches rfc6979 test vectors`(case: Pair<Felt, StarknetCurveSignature>) {
        val (hash, expected) = case
        assertEquals(expected, StarknetCurve.sign(RFC6979_PRIVATE_KEY, hash))
    }

    @Test
    fun `signing hash not lower than 2^251 fails`() {
        val tooBig = Felt(BigInteger.TWO.pow(251))
        assertThrows(IllegalArgumentException::class.java) {
            StarknetCurve.sign(PRIVATE_KEY, tooBig)
        }
    }

    @Test
    fun verify() {
        val r = Felt.fromHex("0x66f8955f5c4cbad5c21905ca2a968bc32a183e81069b851b7fc388eceaf57f1")
        val s = Felt.fromHex("0x13d5af50c934213f27a8cc5863aa304165aa886487fcc575fe6e1228879f9fe")
        val positiveResult =
            StarknetCurve.verify(
                publicKey = PUBLIC_KEY,
                hash = Felt.fromHex("0x1"),
                r = r,
                s = s,
            )

        assertTrue(positiveResult)

        val negativeResult =
            StarknetCurve.verify(
                publicKey = PUBLIC_KEY,
                hash = Felt.fromHex("0x1"),
                r = s,
                s = r,
            )
        assertFalse(negativeResult)
    }

    @Test
    fun getPublicKey() {
        val publicKey = StarknetCurve.getPublicKey(PRIVATE_KEY)

        assertEquals(PUBLIC_KEY, publicKey)
    }

    @Test
    fun getPublicKeyInvalid() {
        assertThrows(IllegalArgumentException::class.java) {
            StarknetCurve.getPublicKey(Felt.ZERO)
        }
    }

    @Test
    fun pedersen() {
        val maxFelt = (Felt.PRIME - BigInteger.ONE).toFelt
        // Generated using cairo-lang package
        val cases =
            arrayOf(
                Triple(Felt(1), Felt(2), "0x5bb9440e27889a364bcb678b1f679ecd1347acdedcbf36e83494f857cc58026"),
                Triple(Felt(0), Felt(0), "0x49ee3eba8c1600700ee1b87eb599f16716b0b1022947733551fde4050ca6804"),
                Triple(Felt(1), Felt(0), "0x268a9d47dde48af4b6e2c33932ed1c13adec25555abaa837c376af4ea2f8a94"),
                Triple(Felt(0), Felt(1), "0x46c9aeb066cc2f41c7124af30514f9e607137fbac950524f5fdace5788f9d43"),
                Triple(maxFelt, maxFelt, "0x7258fccaf3371fad51b117471d9d888a1786c5694c3e6099160477b593a576e"),
                Triple(
                    Felt.fromHex("0x7abcde123245643903241432abcde"),
                    Felt.fromHex("0x791234124214214728147241242142a89b812221c21d"),
                    "0x440a3075f082daa47147a22a4cd0c934ef65ea13ef87bf13adf45613e12f6ee",
                ),
                Triple(
                    Felt.fromHex("0x46c9aeb066cc2f41c7124af30514f9e607137fbac950524f5fdace5788f9d43"),
                    Felt.fromHex("0x49ee3eba8c1600700ee1b87eb599f16716b0b1022947733551fde4050ca6804"),
                    "0x68ad69169c41c758ebd02e2fce51716497a708232a45a1b83e82fac1ade326e",
                ),
                Triple(
                    Felt.fromHex("0x15d40a3d6ca2ac30f4031e42be28da9b056fef9bb7357ac5e85627ee876e5ad"),
                    Felt.fromHex("0x43e637ca70a5daac877cba6b57e0b9ceffc5b37d28509e46b4fd2dee968a70c"),
                    "0x4b9281c85cfc5ab1f4046663135329020f57c1a88a50f4423eff37dd5fe81e8",
                ),
                Triple(
                    Felt.fromHex("0x0"),
                    Felt.fromHex("0x15d40a3d6ca2ac30f4031e42be28da9b056fef9bb7357ac5e85627ee876e5ad"),
                    "0x1a0c3e0f68c3ee702017fdb6452339244840eedbb70ab3d4f45e2affd1c9420",
                ),
            )
        for (case in cases) {
            val result = StarknetCurve.pedersen(case.first, case.second)
            assertEquals(Felt.fromHex(case.third), result)
        }
    }

    @Test
    fun pedersenOnElements() {
        // Generated using cairo-lang package
        val cases =
            arrayOf(
                Pair(listOf(), Felt.fromHex("0x49ee3eba8c1600700ee1b87eb599f16716b0b1022947733551fde4050ca6804")),
                Pair(
                    listOf(Felt(123782376), Felt(213984), Felt(128763521321)),
                    Felt.fromHex("0x7b422405da6571242dfc245a43de3b0fe695e7021c148b918cd9cdb462cac59"),
                ),
                Pair(
                    listOf(
                        Felt.fromHex("0x15d40a3d6ca2ac30f4031e42be28da9b056fef9bb7357ac5e85627ee876e5ad"),
                        Felt.fromHex("0x10927538dee311ae5093324fc180ab87f23bbd7bc05456a12a1a506f220db25"),
                    ),
                    Felt.fromHex("0x43e637ca70a5daac877cba6b57e0b9ceffc5b37d28509e46b4fd2dee968a70c"),
                ),
            )
        for ((input, expected) in cases) {
            val resultWithCollection = StarknetCurve.pedersenOnElements(input)
            val resultWithVarargs = StarknetCurve.pedersenOnElements(*input.toTypedArray())
            assertEquals(expected, resultWithCollection)
            assertEquals(expected, resultWithVarargs)
        }
    }
}

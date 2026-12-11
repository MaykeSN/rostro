package app.rostro.core.data.codec

import org.junit.Assert.assertArrayEquals
import org.junit.Test

class VectorCodecTest {
    @Test
    fun roundTripKeepsEveryValue() {
        val vector = floatArrayOf(0f, -1.5f, 3.25f, Float.MIN_VALUE, 0.123456f)
        assertArrayEquals(vector, VectorCodec.decode(VectorCodec.encode(vector)), 0f)
    }
}

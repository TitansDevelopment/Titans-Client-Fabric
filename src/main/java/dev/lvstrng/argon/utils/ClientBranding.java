package dev.lvstrng.argon.utils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Comparator;
import java.util.Optional;

public final class ClientBranding {
	public static final String MOD_ID = "titansclient";
	public static final String CLIENT_NAME = "Titans Client";
	public static final Identifier HUD_ICON = Identifier.of(MOD_ID, "textures/gui/client.png");

	private static final String WINDOW_ICON_PATH = "/assets/titansclient/client.ico";
	private static final String FALLBACK_ICON_PATH = "/assets/titansclient/icon.png";

	private ClientBranding() {
	}

	public static void applyWindowBranding(MinecraftClient client) {
		if (client == null || client.getWindow() == null) {
			return;
		}

		client.getWindow().setTitle(CLIENT_NAME);
		applyWindowIcon(client.getWindow().getHandle());
	}

	public static void applyWindowIcon(long windowHandle) {
		try {
			BufferedImage image = loadWindowIcon();
			if (image == null) {
				return;
			}

			ByteBuffer pixels = toRgbaBuffer(image);
			try (GLFWImage.Buffer icons = GLFWImage.malloc(1)) {
				icons.position(0);
				icons.width(image.getWidth());
				icons.height(image.getHeight());
				icons.pixels(pixels);
				GLFW.glfwSetWindowIcon(windowHandle, icons);
			}
		} catch (Exception ignored) {
		}
	}

	private static BufferedImage loadWindowIcon() throws IOException {
		try (InputStream stream = ClientBranding.class.getResourceAsStream(WINDOW_ICON_PATH)) {
			if (stream != null) {
				byte[] data = stream.readAllBytes();
				BufferedImage icoImage = readIco(data);
				if (icoImage != null) {
					return icoImage;
				}
			}
		}

		try (InputStream stream = ClientBranding.class.getResourceAsStream(FALLBACK_ICON_PATH)) {
			return stream == null ? null : ImageIO.read(stream);
		}
	}

	private static BufferedImage readIco(byte[] data) throws IOException {
		if (data.length < 6) {
			return null;
		}

		ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
		int reserved = Short.toUnsignedInt(buffer.getShort());
		int type = Short.toUnsignedInt(buffer.getShort());
		int count = Short.toUnsignedInt(buffer.getShort());

		if (reserved != 0 || type != 1 || count <= 0 || data.length < 6 + count * 16) {
			return null;
		}

		Optional<IcoEntry> selected = java.util.stream.IntStream.range(0, count)
				.mapToObj(index -> readIcoEntry(data, 6 + index * 16))
				.filter(entry -> entry != null && entry.offset >= 0 && entry.size > 0 && entry.offset + entry.size <= data.length)
				.max(Comparator.comparingInt(entry -> entry.width * entry.height));

		if (selected.isEmpty()) {
			return null;
		}

		IcoEntry entry = selected.get();
		byte[] imageData = java.util.Arrays.copyOfRange(data, entry.offset, entry.offset + entry.size);
		if (isPng(imageData)) {
			return ImageIO.read(new ByteArrayInputStream(imageData));
		}

		return readDibIcon(imageData);
	}

	private static IcoEntry readIcoEntry(byte[] data, int offset) {
		int width = Byte.toUnsignedInt(data[offset]);
		int height = Byte.toUnsignedInt(data[offset + 1]);
		width = width == 0 ? 256 : width;
		height = height == 0 ? 256 : height;

		ByteBuffer buffer = ByteBuffer.wrap(data, offset + 8, 8).order(ByteOrder.LITTLE_ENDIAN);
		int size = buffer.getInt();
		int imageOffset = buffer.getInt();
		return new IcoEntry(width, height, size, imageOffset);
	}

	private static boolean isPng(byte[] data) {
		return data.length >= 8
				&& data[0] == (byte) 0x89
				&& data[1] == 0x50
				&& data[2] == 0x4E
				&& data[3] == 0x47
				&& data[4] == 0x0D
				&& data[5] == 0x0A
				&& data[6] == 0x1A
				&& data[7] == 0x0A;
	}

	private static BufferedImage readDibIcon(byte[] data) {
		if (data.length < 40) {
			return null;
		}

		ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
		int headerSize = buffer.getInt(0);
		if (headerSize < 40 || headerSize > data.length) {
			return null;
		}

		int width = buffer.getInt(4);
		int dibHeight = buffer.getInt(8);
		int height = Math.abs(dibHeight) / 2;
		int bitCount = Short.toUnsignedInt(buffer.getShort(14));
		int compression = buffer.getInt(16);

		if (width <= 0 || height <= 0 || compression != 0 || (bitCount != 32 && bitCount != 24)) {
			return null;
		}

		int colorTableSize = bitCount <= 8 ? (1 << bitCount) * 4 : 0;
		int pixelOffset = headerSize + colorTableSize;
		int rowStride = ((width * bitCount + 31) / 32) * 4;
		if (pixelOffset + rowStride * height > data.length) {
			return null;
		}

		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		boolean bottomUp = dibHeight > 0;
		for (int y = 0; y < height; y++) {
			int sourceY = bottomUp ? height - 1 - y : y;
			int rowOffset = pixelOffset + sourceY * rowStride;
			for (int x = 0; x < width; x++) {
				int pixelOffsetInRow = rowOffset + x * (bitCount / 8);
				int blue = Byte.toUnsignedInt(data[pixelOffsetInRow]);
				int green = Byte.toUnsignedInt(data[pixelOffsetInRow + 1]);
				int red = Byte.toUnsignedInt(data[pixelOffsetInRow + 2]);
				int alpha = bitCount == 32 ? Byte.toUnsignedInt(data[pixelOffsetInRow + 3]) : 255;
				image.setRGB(x, y, (alpha << 24) | (red << 16) | (green << 8) | blue);
			}
		}
		return image;
	}

	private static ByteBuffer toRgbaBuffer(BufferedImage image) {
		ByteBuffer buffer = BufferUtils.createByteBuffer(image.getWidth() * image.getHeight() * 4);
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				int argb = image.getRGB(x, y);
				buffer.put((byte) ((argb >> 16) & 0xFF));
				buffer.put((byte) ((argb >> 8) & 0xFF));
				buffer.put((byte) (argb & 0xFF));
				buffer.put((byte) ((argb >> 24) & 0xFF));
			}
		}
		buffer.flip();
		return buffer;
	}

	private record IcoEntry(int width, int height, int size, int offset) {
	}
}

package com.finnomo.mw.util;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.beans.IntrospectionException;
import java.beans.PropertyDescriptor;
import java.io.ByteArrayOutputStream;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.lang.reflect.InvocationTargetException;
import java.text.ParseException;
import java.util.Map;

import javax.imageio.ImageIO;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.lang.NonNull;

import com.finnomo.mw.constants.AdditionalDataFieldConstant;
import com.finnomo.mw.constants.MerchantTxnIdentifierConstants;
import com.finnomo.mw.constants.PersonalIdentifierContants;
import com.finnomo.mw.constants.QRCodeConstants;
import com.finnomo.mw.dto.AdditionalDataField;
import com.finnomo.mw.dto.MerchantTxnIdentifier;
import com.finnomo.mw.dto.PersonalIdentifier;
import com.finnomo.mw.dto.QRCodeAttributes;
import com.finnomo.mw.dto.QRCodeTag;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.google.zxing.qrcode.encoder.ByteMatrix;
import com.google.zxing.qrcode.encoder.Encoder;
import com.google.zxing.qrcode.encoder.QRCode;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class QRCodeUtil {

    public enum Colors {
        BLUE(0xFF40BAD0), RED(0xFFE91C43), PURPLE(0xFF8A4F9E), ORANGE(0xFFF4B13D), WHITE(0xFFFFFFFF), BLACK(0xFF000000),
        DARK_RED(0xC80600);

        private final int argb;

        Colors(final int argb) {
            this.argb = argb;
        }

        public int getArgb() {
            return argb;
        }
    }

    public static byte[] getQRCodeObjectBytes(@NonNull QRCodeAttributes qrCodeAttributes) {
        byte[] generatedBytes = null;

        try {
            String tlvString = qrCodeAttributes.getTLVString();
            log.info("TLVStr :{}", tlvString);
            String crc = getCRC16(tlvString + "6304");
            QRCodeTag qrCodeTag = QRCodeConstants.getQRCodeConstantsMap().get(QRCodeConstants.CRC);
            qrCodeTag.setValue(crc);
            if (crc.length() < qrCodeTag.getLength()) {
                crc = StringUtils.leftPad(crc, qrCodeTag.getLength() - crc.length(), "0");
                qrCodeTag.setValue(crc);
                log.info("Padded CRC {}, Expected length {}, actual length {}", crc, qrCodeTag.getLength(),
                        crc.length());
            }

            tlvString = tlvString + qrCodeTag.getTLVString();

            log.info("TLVStr with CRC :{}", tlvString);
            generatedBytes = getQRCodeImageBytes(tlvString, 350, 350);
        } catch (WriterException | IOException e) {
            log.error(ExceptionUtils.getStackTrace(e));
        }
        return generatedBytes;
    }

    public static QRCodeAttributes parseQRCodeString(String input) {

        QRCodeAttributes qrCodeAttributes = new QRCodeAttributes();
        String tlvString = null;
        try {
            qrCodeAttributes = (QRCodeAttributes) parseAndSetValues(qrCodeAttributes, input,
                    QRCodeConstants.getQRCodeConstantsMap());
            addAttributes(qrCodeAttributes);
            if (qrCodeAttributes.getCrc() == null) {

                log.info("------------------->>>>>>>>>Invalid QR code String due to CRC tag is missing ");
                qrCodeAttributes = null;
            }
            log.debug("Input String: {}      ", input);
            log.debug("Object created : {}", qrCodeAttributes);

            tlvString = qrCodeAttributes != null ? qrCodeAttributes.getTLVString() : "";
        } catch (ParseException e) {
            qrCodeAttributes = null;
            log.error(e.getMessage());
        }

        log.debug("Generate Value in TLV Format :{}", tlvString);

        return qrCodeAttributes;
    }

    private static void addAttributes(QRCodeAttributes qrCodeAttributes) {
        if (qrCodeAttributes.getMerchantTxnIdentifier() != null
                && qrCodeAttributes.getMerchantTxnIdentifier().getValue() != null)
            try {
                qrCodeAttributes.setMerchantTxnIdentifier(
                        (MerchantTxnIdentifier) parseAndSetValues(qrCodeAttributes.getMerchantTxnIdentifier(),
                                qrCodeAttributes.getMerchantTxnIdentifier().getValue(),
                                MerchantTxnIdentifierConstants.getMerchantTxnIdentifierConstantsMap()));
            } catch (ParseException e) {
                log.error(e.getMessage());
            }

        if (qrCodeAttributes.getPersonalIdentifier() != null
                && qrCodeAttributes.getPersonalIdentifier().getValue() != null)
            try {
                qrCodeAttributes.setPersonalIdentifier(
                        (PersonalIdentifier) parseAndSetValues(qrCodeAttributes.getPersonalIdentifier(),
                                qrCodeAttributes.getPersonalIdentifier().getValue(),
                                PersonalIdentifierContants.getPersonalIdentifierContantsMap()));
            } catch (ParseException e) {
                log.error(e.getMessage());
            }

        if (qrCodeAttributes.getAdditionalDataField() != null
                && qrCodeAttributes.getAdditionalDataField().getValue() != null)
            try {
                qrCodeAttributes.setAdditionalDataField(
                        (AdditionalDataField) parseAndSetValues(qrCodeAttributes.getAdditionalDataField(),
                                qrCodeAttributes.getAdditionalDataField().getValue(),
                                AdditionalDataFieldConstant.getAdditionalDataFieldConstantsMap()));
            } catch (ParseException e) {
                log.error(e.getMessage());
            }

    }

    private static Object parseAndSetValues(Object object, String input, Map<String, QRCodeTag> tagValuesMap)
            throws ParseException {
        int tagSartIndex = 0;
        int taglength = 2;
        int tagContentLenght = 2;

        while (tagSartIndex < input.length()) {

            int tagEndIndex = tagSartIndex + taglength;

            String tag = input.substring(tagSartIndex, tagEndIndex);

            int tagContentLengthStratIndex = tagEndIndex;
            int tagContentLengthEndIndex = tagEndIndex + tagContentLenght;

            String lengthStr = input.substring(tagContentLengthStratIndex, tagContentLengthEndIndex);

            int length = Integer.parseInt(lengthStr);

            int contentStartIndex = tagContentLengthEndIndex;
            int contentEndIndex = contentStartIndex + length;

            if (contentEndIndex > input.length()) {
                contentEndIndex = input.length() - 1;
            }
            String value = input.substring(contentStartIndex, contentEndIndex);

            log.debug("tag :{}  || length : {}  || Value :{} ", tag, lengthStr, value);
            tagSartIndex = tagContentLengthEndIndex + length;

            QRCodeTag field = tagValuesMap.get(tag);

            if (field == null) {
                String message = "Invalid tag , Undefined TAG : " + tag;
                throw new ParseException(message, contentStartIndex);
            } else if (field.getLength() != null && value.length() > field.getLength()) {
                String message = "Invalid tag " + field.getTagIdentifier()
                        + ", length is greater as per specification. Expected lenght : " + field.getLength()
                        + ", actual lenght : " + value.length();
                throw new ParseException(message, contentStartIndex);
            } else if (length != value.length()) {
                String message = "Tag " + field.getTagIdentifier() + ", length not matching. TLV lenght " + length
                        + ", actual lenght " + value.length();
                throw new ParseException(message, contentStartIndex);
            } else
                field.setValue(value);

            callSetter(object, field.getTagName(), field);
        }

        return object;
    }

    public static void callSetter(Object obj, String fieldName, Object value) {
        PropertyDescriptor pd;
        try {
            pd = new PropertyDescriptor(fieldName, obj.getClass());
            pd.getWriteMethod().invoke(obj, value);
        } catch (IntrospectionException | IllegalAccessException | IllegalArgumentException
                | InvocationTargetException e) {
            log.error(ExceptionUtils.getStackTrace(e));
        }
    }

    private static String getCRC16(String tlv) {

        int crc = 0xFFFF;
        int polynomial = 0x1021;

        byte[] bytes = tlv.getBytes();

        for (byte b : bytes) {
            for (int i = 0; i < 8; i++) {
                boolean bit = ((b >> (7 - i) & 1) == 1);
                boolean c15 = ((crc >> 15 & 1) == 1);
                crc <<= 1;
                if (c15 ^ bit)
                    crc ^= polynomial;
            }
        }
        crc &= 0xffff;
        return Integer.toHexString(crc);
    }

    private static byte[] getQRCodeImageBytes(String text, int width, int height) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);
        ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
        // BufferedImage qrImage = MatrixToImageWriter.toBufferedImage(bitMatrix,
        // getMatrixConfig());
        QRCode code = Encoder.encode(text, ErrorCorrectionLevel.H);
        BufferedImage image = null;
        try {
            image = renderQRImage(code, width, height, 4);
        } catch (IllegalStateException e) {
            log.error("error while rendering QR image");
            return new byte[0];
        }
        BufferedImage overly = getOverly();
        BufferedImage combined = addLogoToQRCode(image, overly);

        ImageIO.write(combined, "png", pngOutputStream);
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);
        return pngOutputStream.toByteArray();
    }

    private static BufferedImage renderQRImage(QRCode code, int width, int height, int quietZone) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setBackground(Color.decode(String.valueOf(QRCodeUtil.Colors.WHITE.getArgb())));
        graphics.clearRect(0, 0, width, height);
        graphics.setColor(Color.BLACK);
        ByteMatrix input = code.getMatrix();
        if (input == null) {
            throw new IllegalStateException();
        }
        int inputWidth = input.getWidth();
        int inputHeight = input.getHeight();
        int qrWidth = inputWidth + (quietZone * 2);
        int qrHeight = inputHeight + (quietZone * 2);
        int outputWidth = Math.max(width, qrWidth);
        int outputHeight = Math.max(height, qrHeight);
        int qrImageSize = (Math.min(outputWidth / qrWidth, outputHeight / qrHeight));
        int leftPadding = (outputWidth - (inputWidth * qrImageSize)) / 2;
        int topPadding = (outputHeight - (inputHeight * qrImageSize)) / 2;
        final int FINDER_PATTERN_SIZE = 7;
        final float CIRCLE_SCALE_DOWN_FACTOR = 0.9f;
        int circleSize = (int) (qrImageSize * CIRCLE_SCALE_DOWN_FACTOR);
        for (int inputY = 0, outputY = topPadding; inputY < inputHeight; inputY++, outputY += qrImageSize) {
            for (int inputX = 0, outputX = leftPadding; inputX < inputWidth; inputX++, outputX += qrImageSize) {
                if (input.get(inputX, inputY) == 1
                        && (!(inputX <= FINDER_PATTERN_SIZE && inputY <= FINDER_PATTERN_SIZE
                                || inputX >= inputWidth - FINDER_PATTERN_SIZE && inputY <= FINDER_PATTERN_SIZE
                                || inputX <= FINDER_PATTERN_SIZE && inputY >= inputHeight - FINDER_PATTERN_SIZE))) {
                    graphics.fillOval(outputX, outputY, circleSize, circleSize);
                }
            }
        }

        int positionPatternSize = qrImageSize * FINDER_PATTERN_SIZE;
        createFinderPattern(graphics, leftPadding, topPadding, positionPatternSize);
        createFinderPattern(graphics, leftPadding + (inputWidth - FINDER_PATTERN_SIZE) * qrImageSize, topPadding,
                positionPatternSize);
        createFinderPattern(graphics, leftPadding, topPadding + (inputHeight - FINDER_PATTERN_SIZE) * qrImageSize,
                positionPatternSize);
        return image;
    }

    private static void createFinderPattern(Graphics2D graphics, int x, int y, int circleDiameter) {
        final int WHITE_CIRCLE_DIAMETER = circleDiameter * 5 / 7;
        final int WHITE_CIRCLE_OFFSET = circleDiameter / 7;
        final int MIDDLE_DOT_DIAMETER = circleDiameter * 3 / 7;
        final int MIDDLE_DOT_OFFSET = circleDiameter * 2 / 7;
        graphics.setColor(Color.decode(String.valueOf(QRCodeUtil.Colors.BLACK.getArgb())));
        graphics.fill3DRect(x, y, circleDiameter, circleDiameter, true);
        graphics.setColor(Color.WHITE);
        graphics.fill3DRect(x + WHITE_CIRCLE_OFFSET, y + WHITE_CIRCLE_OFFSET, WHITE_CIRCLE_DIAMETER,
                WHITE_CIRCLE_DIAMETER, true);
        graphics.setColor(Color.decode(String.valueOf(QRCodeUtil.Colors.BLACK.getArgb())));
        graphics.fill3DRect(x + MIDDLE_DOT_OFFSET, y + MIDDLE_DOT_OFFSET, MIDDLE_DOT_DIAMETER, MIDDLE_DOT_DIAMETER,
                true);
    }

    private static BufferedImage getOverly() throws IOException {
		InputStream classloader = Thread.currentThread().getContextClassLoader().getResourceAsStream("images/iPayBrandLogo.png");
		Image image = ImageIO.read(classloader);
		return (BufferedImage)image;
	}

    public static String getQRCodeObjectString(@NonNull QRCodeAttributes qrCodeAttributes) {
        String tlvString = "";

        try {
            tlvString = qrCodeAttributes.getTLVString();
            log.info("TLVStr:{}", tlvString);
            String crc = getCRC16(tlvString + "6304");
            QRCodeTag qrCodeTag = QRCodeConstants.getQRCodeConstantsMap().get(QRCodeConstants.CRC);
            qrCodeTag.setValue(crc);
            if (crc.length() < qrCodeTag.getLength()) {
                crc = StringUtils.leftPad(crc, qrCodeTag.getLength() - crc.length(), "0");
                qrCodeTag.setValue(crc);
                log.info("Padded CRC {}, Expected length {}, actual length {}", crc, qrCodeTag.getLength(),
                        crc.length());
            }

            tlvString = tlvString + qrCodeTag.getTLVString();

            log.info("TLVStr with CRC :{}", tlvString);

        } catch (Exception e) {
            log.error(ExceptionUtils.getStackTrace(e));
        }
        return tlvString;
    }

    public static byte[] getQRCodeBytes(@NonNull String qrCode) {
        byte[] generatedBytes = null;
        log.info("TLVStr:{}", qrCode);

        try {
            generatedBytes = getQRCodeImageBytes(qrCode, 500, 500);
        } catch (WriterException | IOException e) {
            log.error(ExceptionUtils.getStackTrace(e));
        }
        return generatedBytes;
    }

    public static BufferedImage addLogoToQRCode(BufferedImage qrCodeImage, BufferedImage logoImage) {
        BufferedImage combinedImage = new BufferedImage(
                qrCodeImage.getWidth(),
                qrCodeImage.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = combinedImage.createGraphics();
        g2d.drawImage(qrCodeImage, 0, 0, null);

        int logoWidth = logoImage.getWidth();
        int logoHeight = logoImage.getHeight();
        int x = (combinedImage.getWidth() - logoWidth) / 2;
        int y = (combinedImage.getHeight() - logoHeight) / 2;
        g2d.drawImage(logoImage, x, y, null);
        g2d.dispose();

        return combinedImage;
    }
}
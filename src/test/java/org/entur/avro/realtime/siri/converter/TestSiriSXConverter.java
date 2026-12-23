package org.entur.avro.realtime.siri.converter;

import org.entur.avro.realtime.siri.model.SiriRecord;
import org.entur.siri21.util.SiriXml;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import uk.org.siri.siri21.Siri;

import jakarta.xml.bind.JAXBException;
import javax.xml.stream.XMLStreamException;
import java.io.IOException;

import static org.entur.avro.realtime.siri.converter.Converter.avro2Jaxb;
import static org.entur.avro.realtime.siri.converter.Converter.jaxb2Avro;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestSiriSXConverter extends Helper {

    private static String xml;

    @BeforeAll
    public static void init() throws IOException {
        xml = init("src/test/resources/sx.xml");
    }

    @Test
    public void testConvert() throws XMLStreamException, JAXBException {
        Siri s = SiriXml.parseXml(xml);
        // Before jaxb2Avro: reading lazily initialised JAXB lists (e.g. Keywords) adds empty elements to s
        String expected = SiriXml.toXml(s);

        printStats(s);

        SiriRecord siriRecord = jaxb2Avro(s);

        Siri siri = avro2Jaxb(siriRecord);

        assertEquals(expected, SiriXml.toXml(siri));
    }


    @Test
    public void testConvertReferencesConditionsAndTrainNumbers() throws XMLStreamException, JAXBException, IOException {
        Siri s = SiriXml.parseXml(init("src/test/resources/sx-references-conditions-train-numbers.xml"));
        String expected = SiriXml.toXml(s);

        SiriRecord siriRecord = SiriRecord.getDecoder().decode(SiriRecord.getEncoder().encode(jaxb2Avro(s)));
        String roundTripped = SiriXml.toXml(avro2Jaxb(siriRecord));

        assertEquals(expected, roundTripped);
        assertTrue(!roundTripped.contains("<Keywords"), "empty Keywords is not valid SIRI");
        for (String element : new String[]{"<CountryRef>at</CountryRef>", "<RelatedToRef>", "<RelatedAs>effect",
                "<Name xml:lang=\"de\">TST</Name>", "<AlertCause>unknown", "<TrainNumberRef>TST:TrainNumber:101",
                "<Condition>replacementRide", "<Condition>disruption", "<AdviceType>useReplacementBus"}) {
            assertTrue(roundTripped.contains(element), element);
        }
    }

    @Test
    public void testNativeAvroSerializtion() throws XMLStreamException, JAXBException, IOException {
        Siri s = SiriXml.parseXml(xml);
        SiriRecord siriRecord = jaxb2Avro(s);

        byte[] endcodedData = SiriRecord.getEncoder().encode(siriRecord).array();

        SiriRecord decodedObject = SiriRecord.getDecoder().decode(endcodedData);

        assertEquals(siriRecord, decodedObject);
    }
}

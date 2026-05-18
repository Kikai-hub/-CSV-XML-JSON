package ru.netology;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.File;
import java.util.ArrayList;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.ColumnPositionMappingStrategy;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import com.google.gson.reflect.TypeToken;
import java.util.List;

public class Main {

    public static void main(String[] args) {
    // Задача 1: CSV → JSON
    String[] columnMapping = {"id", "firstName", "lastName", "country", "age"};
    String csvFileName = "data.csv";
    List<Employee> csvList = parseCSV(columnMapping, csvFileName);
    String csvJson = listToJson(csvList);
    writeString(csvJson, "data.json");

    // Задача 2: XML → JSON
    String xmlFileName = "data.xml";
    List<Employee> xmlList = parseXML(xmlFileName);
    String xmlJson = listToJson(xmlList);
    writeString(xmlJson, "data2.json");
    }

    private static List<Employee> parseXML(String fileName) {
    List<Employee> employees = new ArrayList<>();
    try {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(new File(fileName));
        document.getDocumentElement().normalize();

        NodeList nodeList = document.getElementsByTagName("employee");
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;
                long id = Long.parseLong(element.getElementsByTagName("id").item(0).getTextContent());
                String firstName = element.getElementsByTagName("firstName").item(0).getTextContent();
                String lastName = element.getElementsByTagName("lastName").item(0).getTextContent();
                String country = element.getElementsByTagName("country").item(0).getTextContent();
                int age = Integer.parseInt(element.getElementsByTagName("age").item(0).getTextContent());
                employees.add(new Employee(id, firstName, lastName, country, age));
            }
        }
    }   catch (Exception e) {
        System.err.println("Ошибка парсинга XML: " + e.getMessage());
    }
    return employees;
    }

    private static List<Employee> parseCSV(String[] columnMapping, String fileName) {
        try (FileReader reader = new FileReader(fileName)) {
            // Настройка стратегии маппинга колонок
            ColumnPositionMappingStrategy<Employee> strategy = new ColumnPositionMappingStrategy<>();
            strategy.setType(Employee.class);
            strategy.setColumnMapping(columnMapping);

            // Парсинг CSV
            CsvToBean<Employee> csvToBean = new CsvToBeanBuilder<Employee>(reader)
                    .withMappingStrategy(strategy)
                    .build();

            return csvToBean.parse();
        } catch (IOException e) {
            System.err.println("Ошибка чтения файла: " + e.getMessage());
            return List.of(); // пустой список в случае ошибки
        }
    }

    private static String listToJson(List<Employee> list) {
        // Настраиваем Gson с красивым форматированием (опционально)
        GsonBuilder builder = new GsonBuilder();
        Gson gson = builder.setPrettyPrinting().create();

        // Определяем тип списка для корректной сериализации
        Type listType = new TypeToken<List<Employee>>() {}.getType();
        return gson.toJson(list, listType);
    }

    private static void writeString(String json, String fileName) {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(json);
            System.out.println("JSON успешно записан в файл " + fileName);
        } catch (IOException e) {
            System.err.println("Ошибка записи в файл: " + e.getMessage());
        }
    }
}
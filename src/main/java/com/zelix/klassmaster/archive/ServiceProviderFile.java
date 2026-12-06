package com.zelix.klassmaster.archive;

import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.*;

import java.io.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class ServiceProviderFile {
    public static final int SERVICES_PREFIX_LENGTH = "META-INF/services/".length();
    public OrderedIndexedMap lines = new OrderedIndexedMap();
    public ArrayList providerClassNames = new ArrayList();
    public boolean compressed;
    public String serviceName;

    public ServiceProviderFile(ZipFile zipFile1, ZipEntry zipEntry1) throws ZKMException, IOException {
        if (zipEntry1.getMethod() == 8) {
            this.compressed = true;
        } else {
            this.compressed = false;
        }

        this.serviceName = zipEntry1.getName().substring(SERVICES_PREFIX_LENGTH).trim();
        InputStream inputStream1 = null;
        BufferedReader bufferedReader = null;

        try {
            inputStream1 = zipFile1.getInputStream(zipEntry1);
            bufferedReader = ZKMFileUtils.createBomAwareReader(inputStream1, "UTF-8", (ObservableHolder) null);

            String text;
            while ((text = bufferedReader.readLine()) != null) {
                String text2 = text;
                int index = text.indexOf("#");
                if (index != -1) {
                    if (index > 0) {
                        text2 = text.substring(0, index - 1);
                    } else {
                        text2 = "";
                    }
                }

                text2 = text2.trim();
                if (text2.length() > 0) {
                    this.providerClassNames.add(text2);
                    this.lines.put(text, text2);
                } else {
                    this.lines.put(text, null);
                }
            }
        } finally {
            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (IOException iOException1) {}
            } else if (inputStream1 != null) {
                try {
                    inputStream1.close();
                } catch (IOException iOException) {}
            }
        }
    }

    public void mergeFrom(ServiceProviderFile serviceProviderFile1) {
        if (!this.compressed && !serviceProviderFile1.compressed) {
            this.compressed = false;
        } else {
            this.compressed = true;
        }

        HashSet hashSet = ZKMUtils.createHashSet();
        Iterator iterator = this.lines.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            String text = (String) entry.getValue();
            if (text != null) {
                hashSet.add(text);
            }
        }

        iterator = serviceProviderFile1.lines.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry1 = (Entry) iterator.next();
            String text2 = (String) entry1.getKey();
            String text3 = (String) entry1.getValue();
            if (text3 != null) {
                if (hashSet.add(text3)) {
                    this.lines.put(text2, text3);
                }
            } else if (!this.lines.containsKey(text2)) {
                this.lines.put(text2, null);
            }
        }
    }

    public void writeTranslated(ZipOutputStream zipOutputStream1, Long long1, EnumerableMap enumerableMap,
            boolean flag) throws IOException {
        ZipEntryWriter zipEntryWriter = new ZipEntryWriter(zipOutputStream1, this.getTranslatedEntryName(enumerableMap), flag);
        PrintWriter printWriter = null;
        boolean flag2 = false;

        try {
            flag2 = true;
            printWriter = new PrintWriter(new OutputStreamWriter(zipEntryWriter.getOutputStream(), "UTF-8"));
            Iterator iterator = this.lines.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                String message = (String) entry.getKey();
                String text = (String) entry.getValue();
                if (text != null) {
                    String text2 = text.replace('.', '/');
                    String text3 = (String) ZKMUtils.mapOrSelf(text2, enumerableMap);
                    if (!text2.equals(text3)) {
                        message = ZKMStringUtils.replaceAll(message, text, text3.replace('/', '.'));
                    }
                }

                printWriter.println(message);
            }

            printWriter.flush();
            flag2 = false;
        } finally {
            if (flag2) {
                if (printWriter != null) {
                    printWriter.close();
                }
            }
        }

        printWriter.close();
        zipEntryWriter.writeEntry(long1);
    }

    public String getTranslatedEntryName(EnumerableMap enumerableMap) {
        String text = ((String) ZKMUtils.mapOrSelf(this.serviceName.replace('.', '/'), enumerableMap)).replace('/', '.');
        return "META-INF/services/" + text;
    }

    public String getServiceName() {
        return this.serviceName;
    }

    public boolean isCompressed() {
        return this.compressed;
    }

    public void collectReferencedClasses(String text, Map map1) {
        String text2 = "'META-INF/services/" + this.serviceName + "' in '" + text + "'";
        ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(ZKMUtils.dotsToSlashes(this.serviceName));
        if (programClass1 != null) {
            map1.put(programClass1, text2);
        }

        int index = 0;
        int index2 = 0;

        for (ArrayList arrayList = this.providerClassNames; index2 < arrayList.size(); arrayList = this.providerClassNames) {
            ProgramClass programClass2 = ClassHierarchyNode.findProgramClass(ZKMUtils.dotsToSlashes((String) this.providerClassNames.get(index)));
            if (programClass2 != null) {
                map1.put(programClass2, text2);
            }

            index2 = ++index;
        }
    }
}

import com.itextpdf.text.pdf.*;
import com.itextpdf.text.Document;
import com.itextpdf.text.*;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.*;
import java.util.ArrayDeque;

public class ReportPDF {
    public ReportPDF(OutputStream out, String db, ArrayDeque<String[]> dbTable, String ss_user, Boolean ss_role, String start, String end, String search, String word, String header, String footer){
        Document d;
        boolean role = ss_role;
        String owner = ss_user;
        String[] row;
        
        boolean empty = false;
        if(dbTable.isEmpty()) empty = true;
        
        //set db table
        try {
            d = new Document();
            LocalDateTime now = LocalDateTime.now();
            String file_timestamp = now.format(DateTimeFormatter.ofPattern("mmssSS"));
            String timestamp = now.format(DateTimeFormatter.ofPattern("MM/dd/yyyy - HH:mm:ss"));
            // 1 - admin, 0 - guest: set page size (letter size, half letter size)
            Rectangle rect = (role) ? new Rectangle(PageSize.LETTER) : new Rectangle(396,612);
            String filename = (role) ? "AdminReport_"+(file_timestamp)+".pdf" : "GuestReport_"+(file_timestamp)+".pdf";
            
            rect = rect.rotate();
            d.setPageSize(rect);
            
            // custom fonts
            Font[] fonts = {
                new Font(Font.FontFamily.TIMES_ROMAN, 24, Font.BOLD), // Title Font
                new Font(Font.FontFamily.TIMES_ROMAN, 12, Font.NORMAL), // Content Font
                new Font(Font.FontFamily.TIMES_ROMAN, 12, Font.ITALIC, BaseColor.DARK_GRAY), // Timestamp, Page num, & Owner Font
                new Font(Font.FontFamily.TIMES_ROMAN, 12, Font.BOLD) // Title Font
            };
            
            // font types
            Font n = fonts[1];
            Font b = fonts[3];
            Font i = fonts[2];            
            Font h1 = fonts[0];
            
            // conditional types
            String type = (db.equals("db")) ? "ACTIVE LEARNING USER LIST" : ((db.equals("pg")) ? "ACTIVE LEARNING COURSE LIST" : "ACTIVE LEARNING GRADES REPORT");
            
            // canvas
            PdfWriter writer = PdfWriter.getInstance(d, out);
            
            footerStamper stamper = new footerStamper(header, footer, ss_user, fonts);
            writer.setPageEvent(stamper);
            d.open();

            // type of report
            d.add(np(type, h1, Element.ALIGN_CENTER));
            d.add(np("created: "+timestamp, n, Element.ALIGN_CENTER));
            
            d.add(new Paragraph(" "));
            // date constraint
            if(!(start.equals(""))){
                DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                DateTimeFormatter newformat = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
                LocalDate s = LocalDate.parse(start,format);
                LocalDate e = LocalDate.parse(end,format);
                String startstr = s.format(newformat);
                String endstr = e.format(newformat);
                d.add(np("From "+startstr+" to "+endstr, n, Element.ALIGN_CENTER));
                d.add(new Paragraph(" "));
            }
            
            PdfPTable t = new PdfPTable(2);
            
            
            // header cells
            switch(db){
                case "db":
                    t = new PdfPTable(2);
                    t.getDefaultCell().setPadding(8);
                    t.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
                    if (role) {
                        t.addCell(new Phrase("Username", b));
                        t.addCell(new Phrase("Role", b));
                    } else {
                        t.addCell(new Phrase("Username", b));
                        t.addCell(new Phrase("Password", b));
                    }
                    
                    // db table contents
                    while(!dbTable.isEmpty()){
                        row = dbTable.pop();
                        // admin
                        if (role){
                            if (row[0].equals(owner)) t.addCell(new Phrase("*"+row[0], n));
                            else t.addCell(new Phrase(row[0], n));
                            t.addCell(new Phrase(row[2], n));
                        // guest
                        } else if (row[0].equals(owner)){   
                            t.addCell(new Phrase("*"+row[0], n));
                            t.addCell(new Phrase(row[1], n));
                        }
                    }
                    
                    break;
                    
                case "pg":
                    t = new PdfPTable(3);
                    t.getDefaultCell().setPadding(8);
                    t.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
                    t.addCell(new Phrase("Course", b));
                    t.addCell(new Phrase("Start Date", b));
                    t.addCell(new Phrase("End Date", b));
                    
                    // pg table contents
                    while(!dbTable.isEmpty()){
                        row = dbTable.pop();
                        // admin
                        if (role){
                            t.addCell(new Phrase(row[0], n));
                            t.addCell(new Phrase(row[1], n));
                            t.addCell(new Phrase(row[2], n));
                        }else{
                            t.addCell(new Phrase(row[0], n));
                            t.addCell(new Phrase(row[1], n));
                            t.addCell(new Phrase(row[2], n));
                        }
                    }
                    
                    break;
                    
                case "my":
                    search = search.substring(0,1).toUpperCase() + search.substring(1);
                    d.add(np("Grades Report for "+search+" "+word, n, Element.ALIGN_CENTER));
                    d.add(new Paragraph(" "));
                    
                    t = new PdfPTable(4);
                    t.getDefaultCell().setPadding(8);
                    t.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
                    if (role) {
                        t.addCell(new Phrase("Student", b));
                        t.addCell(new Phrase("Course", b));
                        t.addCell(new Phrase("Date Enrolled", b));
                        t.addCell(new Phrase("Grade", b));
                    } else {
                        t = new PdfPTable(3);
                        t.getDefaultCell().setPadding(8);
                        t.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
                        t.addCell(new Phrase("Course", b));
                        t.addCell(new Phrase("Date Enrolled", b));
                        t.addCell(new Phrase("Grade", b));
                    }
                    
                    // pg table contents
                    if (!empty){
                        while(!dbTable.isEmpty()){
                            row = dbTable.pop();
                            // admin
                            if (role){
                                t.addCell(new Phrase(row[0], n));
                                t.addCell(new Phrase(row[1], n));
                                t.addCell(new Phrase(row[2], n));
                                t.addCell(new Phrase(row[3], n));
                            }else{
                                t.addCell(new Phrase(row[1], n));
                                t.addCell(new Phrase(row[2], n));
                                t.addCell(new Phrase(row[3], n));
                            }
                        }
                    }
                    
                    break;
            }
            d.add(t);
            if(empty){
                d.add(np("No Results Found", n, Element.ALIGN_CENTER));
            }
            
            d.close();
        } catch (Exception e){
            e.printStackTrace();
        }
    }
    
    static Paragraph np(String text, Font font, int align) {
        Paragraph p = new Paragraph(text, font);
        p.setAlignment(align);
        return p;
    }
}

class footerStamper extends PdfPageEventHelper{
    Font[] fonts;
    String ss_user;
    PdfTemplate total;
    Font i;
    String header, footer;

    public footerStamper(String header, String footer, String owner, Font[] fonts) {
        this.header = header;
        this.footer = footer;
        
        this.ss_user = owner;
        this.fonts = fonts;
        this.i = fonts[2];
    }
    
    @Override
    public void onOpenDocument(PdfWriter writer, Document d) {
        total = writer.getDirectContent().createTemplate(30, 16);
    }

    @Override
    public void onEndPage(PdfWriter writer, Document d){  
        
        PdfContentByte cb = writer.getDirectContent();
        String pageNum = "Page " + writer.getPageNumber() + " of ";
        String owner = "Owner: "+ss_user; 

        float x = d.right() - writer.getPageSize().getWidth()*0.01f ;
        float y = 30f; 
        
        Phrase p1 = new Phrase(owner, i);
        ColumnText.showTextAligned(cb, Element.ALIGN_LEFT, p1, d.left(), y, 0);
        
        Phrase p2 = new Phrase(pageNum, i);
        ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT, p2, x, y, 0);
        
        Phrase p3 = new Phrase(header, i);
        ColumnText.showTextAligned(cb, Element.ALIGN_CENTER, p3, x - writer.getPageSize().getWidth()*0.43f, writer.getPageSize().getHeight()-y, 0);
        
        Phrase p4 = new Phrase(footer, i);
        ColumnText.showTextAligned(cb, Element.ALIGN_CENTER, p4, x - writer.getPageSize().getWidth()*0.43f, y, 0);
        
        cb.addTemplate(total, x, y);
    }

    @Override
    public void onCloseDocument(PdfWriter writer, Document d) {
        ColumnText.showTextAligned(total,Element.ALIGN_LEFT, new Phrase(String.valueOf(writer.getPageNumber() - 1), i),4,0,0);
    }
}



/**
 * Copyright (C) 2011-2015 The XDocReport Team <xdocreport@googlegroups.com>
 * <p>
 * All rights reserved.
 * <p>
 * Permission is hereby granted, free  of charge, to any person obtaining
 * a  copy  of this  software  and  associated  documentation files  (the
 * "Software"), to  deal in  the Software without  restriction, including
 * without limitation  the rights to  use, copy, modify,  merge, publish,
 * distribute,  sublicense, and/or sell  copies of  the Software,  and to
 * permit persons to whom the Software  is furnished to do so, subject to
 * the following conditions:
 * <p>
 * The  above  copyright  notice  and  this permission  notice  shall  be
 * included in all copies or substantial portions of the Software.
 * <p>
 * THE  SOFTWARE IS  PROVIDED  "AS  IS", WITHOUT  WARRANTY  OF ANY  KIND,
 * EXPRESS OR  IMPLIED, INCLUDING  BUT NOT LIMITED  TO THE  WARRANTIES OF
 * MERCHANTABILITY,    FITNESS    FOR    A   PARTICULAR    PURPOSE    AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE
 * LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION
 * OF CONTRACT, TORT OR OTHERWISE,  ARISING FROM, OUT OF OR IN CONNECTION
 * WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package fr.opensagres.poi.xwpf.converter.core.styles;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.junit.Test;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTRow;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTbl;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblGrid;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTc;

public class TableInfoSdtCellTestCase
{

    /**
     * A cell inside a w:sdt is not returned by XWPFTableRow#getTableCells(), which is unmodifiable since POI 5.5.0.
     */
    @Test
    public void cellInsideSdt()
        throws Exception
    {
        try (XWPFDocument document = new XWPFDocument( Data.class.getResourceAsStream( "TestAlign.docx" ) ))
        {
            CTTbl ctTbl = CTTbl.Factory.newInstance();
            ctTbl.addNewTblPr();
            CTTblGrid grid = ctTbl.addNewTblGrid();
            grid.addNewGridCol().setW( 1000 );
            grid.addNewGridCol().setW( 1000 );
            CTRow ctRow = ctTbl.addNewTr();
            ctRow.addNewTc().addNewP();
            CTTc sdtTc = ctRow.addNewSdt().addNewSdtContent().addNewTc();
            sdtTc.addNewP();

            XWPFTable table = new XWPFTable( ctTbl, document );
            XWPFTableRow row = table.getRow( 0 );
            assertEquals( 1, row.getTableCells().size() );

            TableInfo tableInfo = new TableInfo( table, new XWPFStylesDocument( document ) );

            TableCellInfo first = tableInfo.getCellInfo( row.getTableCells().get( 0 ) );
            assertTrue( first.isFirstCol() );
            assertFalse( first.isLastCol() );

            // Each wrapper of the same w:tc must resolve to the same info
            for ( int i = 0; i < 2; i++ )
            {
                TableCellInfo last = tableInfo.getCellInfo( new XWPFTableCell( sdtTc, row, document ) );
                assertNotNull( last );
                assertFalse( last.isFirstCol() );
                assertTrue( last.isLastCol() );
            }
            assertEquals( 1, row.getTableCells().size() );
        }
    }
}

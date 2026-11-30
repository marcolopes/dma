/*******************************************************************************
 * Copyright 2008-2026 Marco Lopes (marcolopespt@gmail.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Contributors
 * Marco Lopes (marcolopespt@gmail.com)
 *******************************************************************************/
package org.dma.java.io;

import java.awt.Desktop;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.net.URI;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;

import org.dma.java.util.StringList;
import org.dma.java.util.StringUtils;
import org.dma.java.util.SystemUtils;

public class CustomFile extends File {

	/**
	 * Unicode Byte Order Mark<br>
	 * http://unicode.org/faq/utf_bom.html
	 */
	public static final char[] UTF8_BOM_BYTES = new char[]{0xEF,0xBB,0xBF};
	public static final String UTF8_BOM = new String(UTF8_BOM_BYTES);
	public static final String UTF16_BOM = "\ufeff";

	public static final Charset UTF8_CHARSET = StandardCharsets.UTF_8;
	public static final Charset UTF16_CHARSET = StandardCharsets.UTF_16;
	public static final Charset ISO_CHARSET = StandardCharsets.ISO_8859_1;
	public static final Charset WIN1252_CHARSET = Charset.forName("Windows-1252");

	public static final int BASE64_LINE_LENGTH = 64;
	public static final int STRING_BUFFER_LENGTH = 4096;

	/** Replace an existing file AND copy attributes */
	public static final CopyOption[] COPY_OPTIONS = new CopyOption[]{
		StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES};

	/** Replace an existing file */
	public static final CopyOption[] MOVE_OPTIONS = new CopyOption[]{
		StandardCopyOption.REPLACE_EXISTING};

	/** Replaces accented and illegal characters */
	public static String normalize(String filename) {
		String plain=StringUtils.unaccent(filename).
				replace('\\','-').replace('/','-').replace('|','-').
				replace(" -","-").replace("- ","-").replace("--","-").
				replace("  "," ").replace(' ','_').replace("__","_");
		return StringUtils.removeAll(plain, '<','>',':','?','*','\"','\n','\r','\t','\f','\0');
	}

	private static File getFile(String pathname, String...more) {
		try{return Paths.get(pathname, more).toFile();
		}catch(Exception e){}
		return null;
	}

	/** Ensures absolute path */
	public CustomFile(File file, String...more) {
		this(file.getPath(), more);
	}

	/** Ensures absolute path */
	public CustomFile(String pathname, String...more) {
		this(getFile(pathname, more));
	}

	/** Ensures absolute path */
	public CustomFile(File file) {
		super(file.getAbsolutePath());
	}


	/**
	 * Generic File Copy<br>
	 * Does not cancel the operation
	 */
	@Deprecated
	public AbstractFileCopy copy() {
		return new AbstractFileCopy(this) {
			@Override
			public boolean cancel() {
				return false;
			}
		};
	}


	/**
	 * Copies the file to DESTINATION
	 * @param dst Can be file or directory
	 */
	public boolean copyTo(File dst, CopyOption...options) {
		if (exists()) try{//destination can be a directory!
			Path target=dst.isDirectory() ? Paths.get(dst.getPath(), getName()) : dst.toPath();
			Files.copy(toPath(), target, options.length==0 ? COPY_OPTIONS : options);
			return true;
		}catch(Exception e){
			System.err.println(e);
		}return false;
	}


	/**
	 * Moves the file to DESTINATION
	 * @param dst Can be file or directory
	 */
	public boolean moveTo(File dst, CopyOption...options) {
		if (exists()) try{//destination can be a directory!
			Path target=dst.isDirectory() ? Paths.get(dst.getPath(), getName()) : dst.toPath();
			Files.move(toPath(), target, options.length==0 ? MOVE_OPTIONS : options);
			return true;
		}catch(Exception e){
			System.err.println(e);
		}return false;
	}


	/** @see File#renameTo(File) */
	public boolean renameTo(String pathname) {
		try{return renameTo(new File(pathname));
		}catch(Exception e){
			System.err.println(e);
		}return false;
	}


	/** @see File#createNewFile() */
	public boolean create() {
		try{return super.createNewFile();
		}catch(Exception e){
			System.err.println(e);
		}return false;
	}


	@Override
	public boolean delete() {
		try{return super.delete();
		}catch(Exception e){
			System.err.println(e);
		}return false;
	}


	/** @see Desktop#open(File) */
	public boolean open() throws Exception {
		if (Desktop.isDesktopSupported()){
			Desktop.getDesktop().open(this);
			return true;
		}return false;
	}


	/**
	 * In windows we use {@link WindowsCommand#WindowsCommand(File, String)}
	 * to avoid CreateProcess error=740
	 * (The requested operation requires elevation)
	 * https://ss64.com/nt/start.html
	 *
	 * @see Command#Command(File, String, List)
	 */
	public Command command(String...args) {
		if (SystemUtils.IS_OS_WINDOWS){
			/*
			 * START "title" [/D path] [options] "command" [parameters]
			 * [/D path] is redundant (defined by WORKING directory parameter)
			 * START "title" "program" parameters
			 */
			StringList list=new StringList("START",
					StringUtils.quote(getName()),
					//"/D "+StringUtils.quote(getParent())),
					StringUtils.quote(getName()));
			list.addAll(Arrays.asList(args));
			return new WindowsCommand(getParentFile(), list.concat(" "));
		}return new Command(getParentFile(), toString(), args);
	}


	public FileInputStream asInputStream() throws FileNotFoundException {
		return new FileInputStream(this);
	}


	public FileOutputStream asOutputStream() throws FileNotFoundException {
		return asOutputStream(false);
	}


	public FileOutputStream asOutputStream(boolean append) throws FileNotFoundException {
		return new FileOutputStream(this, append);
	}


	/** @see URI#toURL() */
	public URL toURL() {
		try{return toURI().toURL();
		}catch(Exception e){
			System.err.println(e);
		}return null;
	}


	public boolean equals(File file) {
		try{return getCanonicalFile().equals(file.getCanonicalFile());
		}catch(Exception e){
			System.err.println(e);
		}return false;
	}


	/** @see Path#getRoot() */
	public String getRoot() {
		try{return toPath().getRoot().toString();
		}catch(Exception e){
			System.err.println(e);
		}return null;
	}


	/** @see File#getPath() */
	@Override
	public String toString() {
		return getPath();
	}


	public static void main(String[] args) throws Exception {

		System.out.println(Folder.current());
		System.out.println(new CustomFile(""));
		System.out.println(new CustomFile("/"));
		System.out.println(new CustomFile("/Users/marcolopes/Temp"));
		System.out.println(new CustomFile("/Users/marcolopes", "Temp"));
		System.out.println(new CustomFile("/Users", "marcolopes", "Temp"));
		System.out.println(new CustomFile("/", "Users", "marcolopes", "Temp"));
		System.out.println(new CustomFile("C:/Users/marcolopes/Temp"));
		System.out.println(new CustomFile("C:/Users/marcolopes", "Temp"));
		System.out.println(new CustomFile("C:/Users", "marcolopes", "Temp"));
		System.out.println(new CustomFile("C:", "Users", "marcolopes", "Temp"));

		CustomFile file=new CustomFile(Folder.temporary(), "mspaint");
		System.out.println(file.command().startReadAndWait());
		System.out.println(file.command().startAndWait());
		file.command().start();

	}


}
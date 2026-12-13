package com.zobia.tests;
import org.junit.jupiter.api.*; import org.openqa.selenium.*; import org.openqa.selenium.chrome.*; import org.openqa.selenium.support.ui.Select; import java.time.Duration; import static org.junit.jupiter.api.Assertions.*;
class BookShelfTest {
 static final String BASE=System.getenv().getOrDefault("BASE_URL","http://localhost:5000"); WebDriver driver;
 @BeforeEach void setUp(){ChromeOptions o=new ChromeOptions();o.addArguments("--headless=new","--no-sandbox","--disable-dev-shm-usage","--disable-gpu","--window-size=1920,1080");driver=new ChromeDriver(o);driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));driver.get(BASE);}
 @AfterEach void tearDown(){if(driver!=null)driver.quit();} String uniq(String p){return p+"-"+System.nanoTime();}
 void add(String t,String a,String g){driver.findElement(By.id("title")).sendKeys(t);driver.findElement(By.id("author")).sendKeys(a);new Select(driver.findElement(By.id("genre"))).selectByVisibleText(g);driver.findElement(By.id("add-btn")).click();}
 WebElement row(String t){return driver.findElement(By.xpath("//tr[td[@class='book-title' and normalize-space()='"+t+"'] ]"));} String cell(String t,String c){return row(t).findElement(By.className(c)).getText();} int count(){return Integer.parseInt(driver.findElement(By.id("book-count")).getText());} void search(String s){driver.findElement(By.id("search")).sendKeys(s);driver.findElement(By.id("search-btn")).click();}
 @Test void pageTitleIsCorrect(){assertEquals("BookShelf",driver.getTitle());}
 @Test void headingShowsStudentName(){String heading=driver.findElement(By.id("app-heading")).getText();assertTrue(heading.contains("Zobia Akbar"));assertTrue(heading.contains("FA23-BDS-046"));}
 @Test void addFormElementsArePresent(){assertTrue(driver.findElement(By.id("title")).isDisplayed());assertTrue(driver.findElement(By.id("author")).isDisplayed());assertTrue(driver.findElement(By.id("genre")).isDisplayed());assertTrue(driver.findElement(By.id("add-btn")).isDisplayed());}
 @Test void addValidBookAppearsInList(){String t=uniq("Book");add(t,"Some Author","Fiction");assertTrue(row(t).isDisplayed());}
 @Test void successMessageAfterAdd(){add(uniq("Msg"),"Author","Other");assertTrue(driver.findElement(By.id("success-msg")).getText().contains("Book added successfully"));}
 @Test void emptyTitleShowsError(){driver.findElement(By.id("add-btn")).click();assertTrue(driver.findElement(By.id("error-msg")).getText().contains("Title is required"));}
 @Test void tooLongTitleShowsError(){driver.findElement(By.id("title")).sendKeys("a".repeat(101));driver.findElement(By.id("add-btn")).click();assertTrue(driver.findElement(By.id("error-msg")).getText().contains("at most 100"));}
 @Test void authorIsDisplayed(){String t=uniq("Auth");add(t,"Jane Austen","Fiction");assertEquals("Jane Austen",cell(t,"book-author"));}
 @Test void genreIsSaved(){String t=uniq("Genre");add(t,"Carl Sagan","Science");assertEquals("Science",cell(t,"book-genre"));}
 @Test void newBookStartsAsUnread(){String t=uniq("Unread");add(t,"x","Other");assertEquals("Unread",cell(t,"book-status"));}
 @Test void markReadChangesStatus(){String t=uniq("Read");add(t,"x","Other");row(t).findElement(By.className("read-btn")).click();assertEquals("Read",cell(t,"book-status"));}
 @Test void deleteRemovesBook(){String t=uniq("Del");add(t,"x","Other");row(t).findElement(By.className("delete-btn")).click();new org.openqa.selenium.support.ui.WebDriverWait(driver,Duration.ofSeconds(5)).until(d -> d.findElements(By.xpath("//tr[td[@class='book-title' and normalize-space()='"+t+"'] ]")).isEmpty());assertFalse(driver.getPageSource().contains(t));}
 @Test void searchFindsMatchingBook(){String k=uniq("Alpha"),o=uniq("Beta");add(k,"x","Other");add(o,"x","Other");search(k);new org.openqa.selenium.support.ui.WebDriverWait(driver,Duration.ofSeconds(5)).until(d -> d.findElement(By.xpath("//tr[td[@class='book-title' and normalize-space()='"+k+"'] ]")).isDisplayed());assertTrue(row(k).isDisplayed());assertFalse(driver.getPageSource().contains(o));}
 @Test void searchWithNoMatchShowsMessage(){search("zzz-no-such-book-xyz");assertEquals("No books found",driver.findElement(By.id("no-books")).getText());}
 @Test void bookCountIncreasesAfterAdd(){int b=count();add(uniq("Count"),"x","Other");assertEquals(b+1,count());}
 @Test void aboutPageLoadsFromNavigation(){driver.findElement(By.id("nav-about")).click();assertTrue(driver.getCurrentUrl().endsWith("/about"));assertEquals("About BookShelf",driver.findElement(By.id("about-heading")).getText());}
 @Test void homeLinkReturnsToHomePage(){driver.findElement(By.id("nav-about")).click();driver.findElement(By.id("nav-home")).click();assertEquals("BookShelf",driver.getTitle());}
 @Test void healthEndpointReturnsOk(){driver.get(BASE+"/health");assertEquals("OK",driver.findElement(By.tagName("body")).getText().trim());}
}

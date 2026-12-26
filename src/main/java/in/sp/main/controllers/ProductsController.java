package in.sp.main.controllers;

 
import java.io.IOException;
import java.util.Map;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import in.sp.main.entity.Employee;
import in.sp.main.entity.Product;
import in.sp.main.entity.SaleCourse;
import in.sp.main.service.ProductService;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
public class ProductsController 
{
	@Autowired
	ProductService productService;
	
	@Value("${CLOUDINARY_URL}")
	private String cloudinaryUrl;
	
	@GetMapping("/addProducts")
	public String openAddProductPage(
			Model model,
			@RequestParam(name="redirect_attr_success", required = false) String success,
			@RequestParam(name="redirect_attr_error", required = false) String error)
	{
		model.addAttribute("productAttr", new Product());
		
		model.addAttribute("model_success", success);
		model.addAttribute("model_error", error);
		
		
		return "add-products";
	}
	
	@PostMapping("/addCourseForm")
	public String addCourseDetails(
			@ModelAttribute("productAttr") Product product,
	        @RequestParam("courseimage") MultipartFile courseImage,
	        @RequestParam("trainersimage") MultipartFile trainerImage,
	        RedirectAttributes redirectAttributes
			)
	{
		try
		{
			product.setCourseimageUrl(uploadImage(courseImage));
			product.setTrainersimageUrl(uploadImage(trainerImage));
		}
		catch(Exception e)
		{
			e.printStackTrace();
			redirectAttributes.addAttribute("redirect_attr_error", "Image upload failed, course not added");
			return "redirect:/addProducts";
		}
		boolean status = productService.addProductService(product);
		if(status)
		{
			redirectAttributes.addAttribute("redirect_attr_success", "Product added successfully");
		}
		else
		{
			redirectAttributes.addAttribute("redirect_attr_error", "Product not added due to some error");
		}
		return "redirect:/addProducts";
	}
	
	private String uploadImage(MultipartFile file) throws IOException
	{
		if(file.isEmpty())
		{
			return null;
		}
		Cloudinary cloudinary = new Cloudinary(cloudinaryUrl);
		Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap("folder", "crm"));
		return result.get("secure_url").toString();
	}
	
	@GetMapping("/productsList")
	public String openProductsListPage(Model model)
	{
		List<Product> list_products = productService.getAllProductsListService();
		model.addAttribute("model_products_list", list_products);
		return "products-list";
	}
	
	@GetMapping("/courseDetails")
	public String openCourseDetailsPage(@RequestParam("courseName") String coursename, Model model)
	{
		Product product = productService.getProductDetailsService(coursename);
		model.addAttribute("model_product", product);
		return "course-details";
	}
	
	@GetMapping("/saleCourse")
	public String openSaleCoursePage(Model model,
			@RequestParam(name = "redirectAttr_success", required = false) String success,
			@RequestParam(name = "redirectAttr_error", required = false) String error)
	{
		List<String>list_coursenames = productService.getAllCourseNameService();
		model.addAttribute("model_coursename_list", list_coursenames);
		
		model.addAttribute("modelSaleCourseAttr", new SaleCourse());
		
		model.addAttribute("model_success",success);
		model.addAttribute("model_error",error);
		
		return "sale-course";
	}
	
	@PostMapping("/saleCourseForm")
	public String saleCourseForm(HttpSession session, @ModelAttribute("modelSaleCourseAttr") SaleCourse saleCourse, RedirectAttributes redirectAttributes)
	{
		Employee employee = (Employee) session.getAttribute("session_employee");
		String empemail = employee.getEmail();
		
		LocalDate id = LocalDate.now();
		String date1 = id.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		
		LocalTime it = LocalTime.now();
		String time1 = it.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
		
		saleCourse.setEmpemailid(empemail);
		saleCourse.setDate(date1);
		saleCourse.setTime(time1);
		
		boolean status = productService.addSaleCourseDetailsService(saleCourse);
		if(status)
		{
			redirectAttributes.addAttribute("redirectAttr_success", "Course sale successfully");
		}
		else
		{
			redirectAttributes.addAttribute("redirectAttr_error", "Course not saled due to some error");
		}
		
		return"redirect:/saleCourse";
	}
	@GetMapping("/getCoursePrices")
	@ResponseBody
	public Product getCoursePrices(@RequestParam("selectedcourse") String selectedcourse)
	{
      return productService.getSelectedCourseDetailsService(selectedcourse);
	}
	
}

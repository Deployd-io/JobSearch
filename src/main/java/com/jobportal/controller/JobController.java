package com.jobportal.controller;

import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jobportal.dto.JobContactViewDTO;
import com.jobportal.dto.JobDTO;
import com.jobportal.service.JobService;
import com.jobportal.service.SearchService;

@RestController
@RequestMapping("/jobs")
@CrossOrigin("*")
@Slf4j
public class JobController {

	@Autowired
	JobService jobService;

	@Autowired
	SearchService searchService;

	private String classLevel = "Set at class level";


	@GetMapping
	public List<JobDTO> findAll()
	{
		log.debug("Entering method findAll");
		log.debug("<<< Exiting findAll()");
		return jobService.findAll();
	}

	@GetMapping(value = "/{id}")
	public JobDTO findById(@PathVariable( "id" ) String id)
	{
		log.info(">>> Entering findById(id={})", id);
		classLevel = "changing";
		long start = System.currentTimeMillis();
		log.debug("findById(id={}): classLevel → {}", id, classLevel);
		JobDTO result = jobService.findById(id);
		log.error("findById(id)={}: find query executed in {} ms", id, (System.currentTimeMillis() - start));
		log.info("<<< Exiting findById(id={}) -> {}", id, result);
		return result;
	}

	@GetMapping(value = "/contacts/{contactEmail}")
	public List<JobContactViewDTO> findByContactEmail(@PathVariable( "contactEmail" ) String contactEmail)
	{
		log.info(">>> Entering findByContactEmail(contactEmail={})", contactEmail);
		List<JobContactViewDTO> result = jobService.findByContactEmail(contactEmail);
		log.info("<<< Exiting findByContactEmail(contactEmail={}) -> {}", contactEmail, result);
		return result;
	}

	@GetMapping(value = "/contacts/{contactEmail}/count")
	public long countByContactEmail(@PathVariable( "contactEmail" ) String contactEmail,
			@RequestParam(defaultValue = "false") boolean withProposalsOnly)
	{
		log.info(">>> Entering countByContactEmail(contactEmail={},withProposalsOnly={})", contactEmail, withProposalsOnly);
		long result = jobService.countJobsByContactEmail(contactEmail, withProposalsOnly);
		log.info("<<< Exiting countByContactEmail(contactEmail={},withProposalsOnly={}) -> {}", contactEmail, withProposalsOnly, result);
		return result;
	}

	@PostMapping
	public String createJob(@RequestBody JobDTO jobDTO)
	{
		log.debug(">>> Entering createJob(jobDTO={})", jobDTO);
		String result = "";
log.debug("ENTERING: createJob() method, parameters: jobDTO={}", jobDTO);
		try {
			log.debug("createJob(jobDTO={}): result → {}", jobDTO, result);
			result = jobService.createJob(jobDTO);
		} catch (Exception e) {
			e.printStackTrace();;
			log.error("Exception in createJob(jobDTO={}): {}", jobDTO, e.getMessage(), e);
		}
		log.debug("<<< Exiting createJob(jobDTO={})", jobDTO);
		return result;
	}

	@PutMapping
	public void updateJob(@RequestBody JobDTO jobDTO)
	{
		log.debug(">>> Entering updateJob(jobDTO={})", jobDTO);
		String testValue = "Testing my local changes";
log.debug("ENTERING: updateJob() method, parameters: jobDTO={}", jobDTO);
		testValue = "value changed, needs logging";
		log.debug("updateJob(jobDTO={}): testValue → {}", jobDTO, testValue);

		jobService.updateJob(jobDTO);
		log.debug("<<< Exiting updateJob(jobDTO={})", jobDTO);
	}

	@GetMapping(value = "/search")
	public List<JobDTO> search(@RequestParam String term, Pageable p)
	{
		log.debug(">>> Entering search(term={},p={})", term, p);
		log.debug("<<< Exiting search(term={},p={})", term, p);
		return searchService.searchJobsByTerm(term, p);
log.debug("ENTERING: search() method, parameters: term={}, p={}", term, p);
	}

	@GetMapping(value = "/simulate-error")
	public String simulateError()
	{
		log.debug(">>> Entering simulateError()");
		String result = jobService.parseJobBudget("12k-USD");
		log.error("simulateError(): result → {}", result);
		log.info("<<< Exiting simulateError() -> {}", result);
		return result;
	}

	@GetMapping(value = "/simulate-search-error")
	public String simulateSearchError()
	{
		log.debug(">>> Entering simulateSearchError()");
		String result = searchService.applyDynamicFilter("not-a-number");
		log.error("simulateSearchError(): result → {}", result);
		log.info("<<< Exiting simulateSearchError() -> {}", result);
		return result;
	}

}
